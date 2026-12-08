package com.example.studenttaskmanager.di

import com.example.studenttaskmanager.data.remote.ApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val BASE_URL = "https://dummyjson.com/"  // must end with "/"

// Network layer: everything needed to talk to the DummyJSON API.
// All three are `single`: created once and shared by the whole app.
// (Building a new OkHttpClient / Retrofit for every request would waste memory and connections.)
val networkModule = module {

    // HTTP client. The logging interceptor prints every request and response in Logcat (tag "okhttp").
    single {
        OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
            )
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(get())                                       // Koin gives the OkHttpClient above
            .addConverterFactory(GsonConverterFactory.create())  // JSON -> Kotlin classes
            .build()
    }

    // Retrofit writes the code of our ApiService interface
    single<ApiService> { get<Retrofit>().create(ApiService::class.java) }
}
