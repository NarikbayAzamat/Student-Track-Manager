package com.example.studenttaskmanager.domain.model

// The server answered with an error code (404, 500, ...).
// The data layer turns Retrofit's HttpException into this, so the UI does not depend on Retrofit.
class ServerException(val code: Int) : Exception("Server error $code")
