package com.example.studenttaskmanager.data.notification

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

// A Service (Lecture 3) that receives push messages from Firebase Cloud Messaging.
// Android creates it (not Koin), so getting the Firebase objects here is fine.
// Registered in AndroidManifest.xml.
class PushService : FirebaseMessagingService() {

    // FCM gave this phone a new token: save it next to the user's uid
    override fun onNewToken(token: String) {
        Log.d(TAG, "New FCM token: $token")
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return   // saved after sign-in instead
        FirebaseFirestore.getInstance().collection("users").document(uid)
            .set(mapOf("fcmToken" to token), SetOptions.merge())   // merge = keep other fields
    }

    // Called when a message arrives while the app is OPEN.
    // (When the app is in the background, Android shows the notification by itself.)
    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: return
        val body = message.notification?.body ?: message.data["body"].orEmpty()
        Log.d(TAG, "Message received: $title")
        NotificationHelper.showNotification(this, title.hashCode(), title, body)
    }

    companion object {
        private const val TAG = "PushService"
    }
}
