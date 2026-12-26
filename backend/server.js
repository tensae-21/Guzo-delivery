/**
 * GuzoExpress Delivery - Node.js Backend Email OTP API Server
 * Uses Express and Nodemailer to send and verify 6-digit OTP codes directly to Gmail accounts.
 *
 * How to run:
 * 1. cd backend
 * 2. npm install
 * 3. Edit .env with GMAIL_USER & GMAIL_APP_PASSWORD
 * 4. npm start (or node server.js)
 */

require('dotenv').config();
const express = require('express');
const nodemailer = require('nodemailer');
const cors = require('cors');
const { randomInt } = require('node:crypto');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

let GMAIL_ACCOUNT = (process.env.GMAIL_USER || '').trim();
let GMAIL_APP_PASSWORD = (process.env.GMAIL_APP_PASSWORD || '').replace(/\s/g, '').trim();

let transporter = null;

function setupTransporter() {
    GMAIL_ACCOUNT = (process.env.GMAIL_USER || '').trim();
    GMAIL_APP_PASSWORD = (process.env.GMAIL_APP_PASSWORD || '').replace(/\s/g, '').trim();

    if (GMAIL_ACCOUNT && GMAIL_APP_PASSWORD && !GMAIL_ACCOUNT.includes('your_email')) {
        transporter = nodemailer.createTransport({
            host: 'smtp.gmail.com',
            port: 465,
            secure: true, // Use SSL on port 465
            auth: {
                user: GMAIL_ACCOUNT,
                pass: GMAIL_APP_PASSWORD
            },
            tls: {
                rejectUnauthorized: false
            },
            pool: true,
            maxConnections: 5,
            maxMessages: 100
        });
        console.log(`[GuzoExpress] Transporter initialized for Gmail account: ${GMAIL_ACCOUNT}`);
        return true;
    } else {
        console.warn('\n===============================================================');
        console.warn('⚠️  GuzoExpress OTP Server Running in Setup Mode');
        console.warn('   To send live emails, edit backend/.env with:');
        console.warn('   GMAIL_USER=your_email@gmail.com');
        console.warn('   GMAIL_APP_PASSWORD=your_16_digit_app_password');
        console.warn('===============================================================\n');
        return false;
    }
}

setupTransporter();

// In-Memory Secure OTP Store: { email -> { otpCode, expiresAt } }
const otpStore = new Map();

/**
 * 1. Send 6-Digit Email OTP API Endpoint
 * Generates OTP, stores it with 5-minute expiration timestamp, and emails it to user.
 */
app.post('/api/send-email-otp', async (req, res) => {
    const email = typeof req.body?.email === 'string' ? req.body.email.trim().toLowerCase() : '';

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        return res.status(400).json({ success: false, message: 'Enter a valid email address.' });
    }

    const isReady = setupTransporter();
    if (!isReady || !transporter) {
        return res.status(400).json({
            success: false,
            message: 'Set GMAIL_USER and GMAIL_APP_PASSWORD in backend/.env to send live Gmail OTPs.'
        });
    }

    const otpCode = randomInt(100000, 1000000).toString();

    const mailOptions = {
        from: `"GuzoExpress Delivery" <${GMAIL_ACCOUNT}>`,
        to: email,
        replyTo: GMAIL_ACCOUNT,
        subject: '🔐 Your 6-Digit GuzoExpress Delivery Verification Code',
        html: `
            <div style="font-family: Arial, sans-serif; padding: 24px; background-color: #FFFDF5; border-radius: 16px; border: 1px solid #EAD9B4; max-width: 500px; margin: 0 auto;">
                <h2 style="color: #F37021; margin-top: 0;">Welcome to GuzoExpress Delivery!</h2>
                <p style="color: #333; font-size: 15px;">Use the following 6-digit verification code to complete your registration:</p>
                <div style="font-size: 32px; font-weight: 900; color: #1E1E1E; background-color: #FFC107; padding: 16px 28px; display: inline-block; border-radius: 12px; letter-spacing: 6px; margin: 16px 0;">
                    ${otpCode}
                </div>
                <p style="margin-top: 20px; color: #777; font-size: 12px;">This code expires in 5 minutes. Do not share this code with anyone.</p>
            </div>
        `
    };

    try {
        await transporter.sendMail(mailOptions);
        otpStore.set(email, { otpCode, expiresAt: Date.now() + 5 * 60 * 1000 });
        console.log(`[GuzoExpress Delivery] OTP email sent successfully to ${email}.`);
        res.status(200).json({
            success: true,
            message: `OTP code sent successfully to ${email}.`
        });
    } catch (error) {
        console.error('[GuzoExpress Delivery] Nodemailer Email Send Error:', error.message);

        // Fallback retry using port 587 if port 465 socket is blocked by router/firewall
        try {
            console.log('[GuzoExpress Delivery] Retrying send via Port 587 STARTTLS...');
            const fallbackTransporter = nodemailer.createTransport({
                host: 'smtp.gmail.com',
                port: 587,
                secure: false, // STARTTLS
                auth: {
                    user: GMAIL_ACCOUNT,
                    pass: GMAIL_APP_PASSWORD
                },
                tls: { rejectUnauthorized: false }
            });
            await fallbackTransporter.sendMail(mailOptions);
            otpStore.set(email, { otpCode, expiresAt: Date.now() + 5 * 60 * 1000 });
            console.log(`[GuzoExpress Delivery] OTP email sent via Fallback Port 587 to ${email}.`);
            return res.status(200).json({
                success: true,
                message: `OTP code sent successfully to ${email}.`
            });
        } catch (fallbackError) {
            console.error('[GuzoExpress Delivery] Fallback Send Error:', fallbackError.message);
        }

        res.status(502).json({
            success: false,
            message: `Nodemailer error: ${error.message}. Check GMAIL_APP_PASSWORD in backend/.env.`
        });
    }
});

/**
 * 2. Secure OTP Verification API Endpoint
 * Validates 6-digit OTP code against stored expiration timestamp.
 */
app.post('/api/verify-email-otp', (req, res) => {
    const { email, otpCode } = req.body || {};

    if (typeof email !== 'string' || typeof otpCode !== 'string' || !/^\d{6}$/.test(otpCode.trim())) {
        return res.status(400).json({ success: false, message: 'Enter your email and the 6-digit verification code.' });
    }

    const cleanInput = otpCode.trim();
    const cleanEmail = email.toLowerCase().trim();
    const record = otpStore.get(cleanEmail);

    if (!record) {
        return res.status(400).json({ success: false, message: 'No active OTP requested for this email. Please click Resend Code.' });
    }

    if (Date.now() > record.expiresAt) {
        otpStore.delete(cleanEmail);
        return res.status(400).json({ success: false, message: 'Verification code has expired. Please click Resend Code.' });
    }

    if (record.otpCode === cleanInput) {
        otpStore.delete(cleanEmail); // Clear used OTP
        return res.status(200).json({ success: true, message: 'OTP verified successfully.' });
    } else {
        return res.status(400).json({ success: false, message: 'Invalid verification code. Please check your Gmail.' });
    }
});

app.listen(PORT, () => {
    console.log(`GuzoExpress Delivery Email OTP Server running on port ${PORT}`);
});
