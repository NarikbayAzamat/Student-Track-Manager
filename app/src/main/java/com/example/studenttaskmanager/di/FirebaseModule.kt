package com.example.studenttaskmanager.di

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

// Firebase layer: the Firebase objects, each created once (single).
// This is the ONLY place in the app (besides PushService) that gets Firebase objects.
// Repositories get these objects through their constructors.
val firebaseModule = module {
    single<FirebaseAuth> { FirebaseAuth.getInstance() }
    single<FirebaseFirestore> { FirebaseFirestore.getInstance() }
    single<FirebaseAnalytics> { FirebaseAnalytics.getInstance(androidContext()) }   // needs a Context
    single<FirebaseMessaging> { FirebaseMessaging.getInstance() }
}
