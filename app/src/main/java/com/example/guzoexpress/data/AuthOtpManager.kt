package com.example.guzoexpress.data

import android.app.Activity
import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

object AuthOtpManager {
    private const val TAG = "AuthOtpManager"

    /**
     * Send SMS OTP to Ethiopian Number (+251) via Firebase Phone Auth
     */
    fun sendPhoneOtpViaFirebase(
        activity: Activity,
        phoneNumber: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        onCodeSent: (String, PhoneAuthProvider.ForceResendingToken) -> Unit,
        onError: (String) -> Unit
    ) {
        val auth = FirebaseAuth.getInstance()
        val digits = phoneNumber.filter(Char::isDigit)
        val formattedPhone = when {
            phoneNumber.trimStart().startsWith("+") -> "+$digits"
            digits.startsWith("251") -> "+$digits"
            digits.startsWith("0") -> "+251${digits.drop(1)}"
            else -> "+251$digits"
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(formattedPhone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    Log.d(TAG, "Phone auto-verification completed.")
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    Log.e(TAG, "Firebase SMS verification failed: ${e.message}")
                    onError(e.message ?: "SMS verification failed")
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    Log.d(TAG, "Firebase SMS OTP sent.")
                    onCodeSent(verificationId, token)
                }
            })
        if (resendToken != null) {
            optionsBuilder.setForceResendingToken(resendToken)
        }

        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    }

    suspend fun verifyPhoneOtp(verificationId: String, code: String) = withContext(Dispatchers.IO) {
        val credential = PhoneAuthProvider.getCredential(verificationId, code.trim())
        FirebaseAuth.getInstance().signInWithCredential(credential).await().user
            ?: error("Firebase verified the phone number but did not return a user.")
    }

}
