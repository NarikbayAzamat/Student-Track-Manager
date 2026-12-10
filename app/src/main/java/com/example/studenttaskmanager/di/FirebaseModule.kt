package com.example.studenttaskmanager.di

import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.messaging
import org.koin.dsl.module

// Firebase layer: the Firebase objects, each created once (single).
// This is the ONLY place in the app (besides PushService) that writes Firebase.xxx.
// Repositories get these objects through their constructors.
val firebaseModule = module {
    single<FirebaseAuth> { Firebase.auth }
    single<FirebaseFirestore> { Firebase.firestore }
    single<FirebaseAnalytics> { Firebase.analytics }
    single<FirebaseMessaging> { Firebase.messaging }
}
