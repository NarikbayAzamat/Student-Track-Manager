package com.example.studenttaskmanager.presentation.screens.list

import com.google.firebase.firestore.FirebaseFirestoreException
import retrofit2.HttpException
import java.io.IOException

// Turns an error from Firestore or the API into a message for the user (never raw e.message)
fun Throwable.toTasksMessage(): String = when {
    this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
        "You don't have access to these tasks. Please sign in again."
    this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.UNAVAILABLE ->
        "No connection to the server. Check your internet and press Retry."
    this is IOException -> "No internet connection. Check your Wi-Fi and try again."
    this is HttpException -> "Server error (code ${code()}). Please try again later."
    this is IllegalStateException -> "You are signed out. Please sign in again."
    else -> "Something went wrong. Please press Retry."
}
