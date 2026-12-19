package com.example.studenttaskmanager

import androidx.datastore.core.DataStore
import androidx.work.WorkManager
import com.example.studenttaskmanager.data.local.TaskDao
import com.example.studenttaskmanager.data.local.TaskIdeaDao
import com.example.studenttaskmanager.data.remote.ApiService
import com.example.studenttaskmanager.di.appModule
import com.example.studenttaskmanager.di.networkModule
import com.example.studenttaskmanager.presentation.screens.detail.TaskDetailViewModel
import com.example.studenttaskmanager.presentation.screens.edit.AddEditTaskViewModel
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import okhttp3.OkHttpClient
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.koinApplication
import org.koin.test.verify.definition
import org.koin.test.verify.injectedParameters
import org.koin.test.verify.verify
import retrofit2.Retrofit

// Catches Koin mistakes (a missing definition) in a test, before the app runs.
class KoinModulesTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun appModule_hasEverythingItNeeds() {
        appModule.verify(
            // Types that appModule uses but that other modules declare:
            // ApiService (networkModule), Firebase objects (firebaseModule),
            // DAOs, DataStore and WorkManager (databaseModule)
            extraTypes = listOf(
                ApiService::class,
                FirebaseAuth::class, FirebaseFirestore::class,
                FirebaseMessaging::class, FirebaseAnalytics::class,
                TaskDao::class, TaskIdeaDao::class,
                DataStore::class, WorkManager::class
            ),
            // Navigation arguments come from parametersOf(...)
            injections = injectedParameters(
                definition<TaskDetailViewModel>(String::class),
                definition<AddEditTaskViewModel>(String::class, String::class)
            )
        )
    }

    @Test
    fun networkModule_objectsAreSingletons() {
        // Firebase and Room need a real Android phone, so here we only build the network objects
        val app = koinApplication { modules(networkModule) }
        val koin = app.koin

        assertNotNull(koin.get<ApiService>())
        assertSame(koin.get<OkHttpClient>(), koin.get<OkHttpClient>())
        assertSame(koin.get<Retrofit>(), koin.get<Retrofit>())
        assertSame(koin.get<ApiService>(), koin.get<ApiService>())

        app.close()
    }
}
