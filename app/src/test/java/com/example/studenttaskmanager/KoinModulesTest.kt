package com.example.studenttaskmanager

import androidx.lifecycle.SavedStateHandle
import com.example.studenttaskmanager.data.remote.ApiService
import com.example.studenttaskmanager.di.appModule
import com.example.studenttaskmanager.di.networkModule
import com.example.studenttaskmanager.domain.repository.TaskRepository
import com.example.studenttaskmanager.presentation.screens.detail.TaskDetailViewModel
import com.google.firebase.auth.FirebaseAuth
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
            // Types that appModule uses but does not declare itself:
            // ApiService comes from networkModule, SavedStateHandle is given by Android/Koin.
            extraTypes = listOf(ApiService::class, SavedStateHandle::class, FirebaseAuth::class),
            // TaskDetailViewModel gets its Int (taskId) from parametersOf(...)
            injections = injectedParameters(definition<TaskDetailViewModel>(Int::class))
        )
    }

    @Test
    fun allModules_buildTheRepositoryAndNetworkObjects() {
        val app = koinApplication { modules(networkModule, appModule) }
        val koin = app.koin

        // The ViewModels ask for the interface, so it must be registered
        assertNotNull(koin.get<TaskRepository>())
        assertNotNull(koin.get<ApiService>())

        // single = the same object every time
        assertSame(koin.get<OkHttpClient>(), koin.get<OkHttpClient>())
        assertSame(koin.get<Retrofit>(), koin.get<Retrofit>())
        assertSame(koin.get<TaskRepository>(), koin.get<TaskRepository>())

        app.close()
    }
}
