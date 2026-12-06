package com.example.studenttaskmanager.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Creates Retrofit once for the whole app.
object RetrofitClient {

    // The base URL must end with "/"
    private const val BASE_URL = "https://dummyjson.com/"

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create()) // JSON -> Kotlin classes
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)
}
