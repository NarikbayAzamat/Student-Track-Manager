package com.example.studenttaskmanager.domain.repository

// Sign-in / sign-up. Plain Kotlin: the ViewModels do not know it is Firebase.
interface AuthRepository {

    // The signed-in user's id (uid), or null if nobody is signed in
    val currentUserId: String?

    // The signed-in user's email (shown in Settings)
    val currentUserEmail: String?

    suspend fun signIn(email: String, password: String)

    suspend fun signUp(email: String, password: String)

    fun signOut()
}
