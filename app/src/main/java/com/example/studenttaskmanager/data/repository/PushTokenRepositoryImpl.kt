package com.example.studenttaskmanager.data.repository

import android.util.Log
import com.example.studenttaskmanager.domain.repository.PushTokenRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

// Gets the FCM token and saves it in users/{uid} as the field "fcmToken".
class PushTokenRepositoryImpl(
    private val messaging: FirebaseMessaging,
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) : PushTokenRepository {

    override suspend fun saveToken() {
        val uid = auth.currentUser?.uid ?: return
        val token = messaging.token.await()
        // Copy this line from Logcat to send a test message in the Firebase console
        Log.d(TAG, "FCM token: $token")
        db.collection("users").document(uid)
            .set(mapOf("fcmToken" to token), SetOptions.merge())   // merge = do not delete other fields
            .await()
    }

    companion object {
        private const val TAG = "PushToken"
    }
}
