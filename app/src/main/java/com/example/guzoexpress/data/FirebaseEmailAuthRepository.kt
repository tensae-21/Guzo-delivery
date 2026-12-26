package com.example.guzoexpress.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

object FirebaseEmailAuthRepository {
    private val auth: FirebaseAuth
        get() = FirebaseAuth.getInstance()

    suspend fun createAccount(email: String, password: String): FirebaseUser {
        return auth.createUserWithEmailAndPassword(email.trim(), password).await().user
            ?: error("Firebase created the account but did not return a user.")
    }

    suspend fun signIn(email: String, password: String): FirebaseUser {
        return auth.signInWithEmailAndPassword(email.trim(), password).await().user
            ?: error("Firebase signed in the account but did not return a user.")
    }

    suspend fun sendVerificationEmail() {
        val user = auth.currentUser ?: error("Sign in before requesting an email verification link.")
        user.sendEmailVerification().await()
    }

    suspend fun reloadAndIsEmailVerified(): Boolean {
        val user = auth.currentUser ?: error("No signed-in Firebase account was found.")
        user.reload().await()
        return auth.currentUser?.isEmailVerified == true
    }

    fun signOut() {
        auth.signOut()
    }
}
