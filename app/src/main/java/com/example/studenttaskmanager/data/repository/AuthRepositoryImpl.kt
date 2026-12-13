package com.example.studenttaskmanager.data.repository

import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

// Firebase Authentication with email + password.
// FirebaseAuth comes from Koin (di/FirebaseModule.kt). Errors are not caught here:
// the LoginViewModel turns them into readable messages.
class AuthRepositoryImpl(
    private val auth: FirebaseAuth
) : AuthRepository {

    // Firebase remembers the user on the phone, so after reopening the app this is not null
    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override val currentUserEmail: String?
        get() = auth.currentUser?.email

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    override fun signOut() {
        auth.signOut()
    }
}
