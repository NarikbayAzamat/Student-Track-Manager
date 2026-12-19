package com.example.studenttaskmanager.domain.repository

// Saves this phone's push token (FCM) for the signed-in user, so the server can send them messages.
interface PushTokenRepository {
    suspend fun saveToken()
}
