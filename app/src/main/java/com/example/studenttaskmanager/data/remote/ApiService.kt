package com.example.studenttaskmanager.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// The requests our app can send to DummyJSON.
// Retrofit writes the code of this interface for us (see di/NetworkModule.kt).
interface ApiService {

    // GET https://dummyjson.com/todos?limit=20&skip=40
    @GET("todos")
    suspend fun getTodos(
        @Query("limit") limit: Int,
        @Query("skip") skip: Int
    ): TodosResponse
}
