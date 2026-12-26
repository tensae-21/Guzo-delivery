# Legacy email OTP backend

The Android app's email/password registration now uses Firebase Authentication directly. This backend is not required for Firebase email verification. Configure **Authentication > Sign-in method > Email/Password** in the Firebase console for project `fooddelivaryapp-9fecd`.

The app's phone registration uses Firebase Phone Authentication. Enable the Phone provider in the same Firebase console before using phone OTP. The backend source remains for any separate integrations but is no longer part of the Android authentication flow.
