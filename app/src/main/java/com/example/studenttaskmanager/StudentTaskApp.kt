package com.example.studenttaskmanager

import android.app.Application
import com.example.studenttaskmanager.di.appModule
import com.example.studenttaskmanager.di.databaseModule
import com.example.studenttaskmanager.di.firebaseModule
import com.example.studenttaskmanager.di.networkModule
import com.example.studenttaskmanager.data.notification.NotificationHelper
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

// Runs once when the app process starts, before any Activity.
// This is where Koin is started and gets all our modules.
// Registered in AndroidManifest.xml with android:name=".StudentTaskApp"
class StudentTaskApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()                       // Koin writes what it creates to Logcat
            androidContext(this@StudentTaskApp)   // lets Koin give out the Android Context
            modules(networkModule, firebaseModule, databaseModule, appModule)
        }
        // Channel for push notifications (needed on Android 8+)
        NotificationHelper.createChannel(this)
    }
}
