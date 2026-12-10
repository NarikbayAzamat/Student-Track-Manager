package com.example.studenttaskmanager

import com.example.studenttaskmanager.domain.repository.AuthRepository

// Fake sign-in for tests: no Firebase, no internet.
class FakeAuthRepository(
    override var currentUserId: String? = "test-uid"
) : AuthRepository {

    override suspend fun signIn(email: String, password: String) {
        currentUserId = "test-uid"
    }

    override suspend fun signUp(email: String, password: String) {
        currentUserId = "test-uid"
    }

    override fun signOut() {
        currentUserId = null
    }
}
