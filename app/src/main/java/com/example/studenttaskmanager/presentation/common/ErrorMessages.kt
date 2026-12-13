package com.example.studenttaskmanager.presentation.common

import androidx.annotation.StringRes
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.domain.model.ServerException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.IOException

// Turns an exception into a short message for the user (from strings.xml).
// The full error goes to Logcat; e.message is never shown.
@StringRes
fun Throwable.toMessageRes(): Int = when {
    this is IOException || this is FirebaseNetworkException -> R.string.error_no_internet
    this is ServerException -> R.string.error_server
    this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.UNAVAILABLE -> R.string.error_no_internet
    this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.PERMISSION_DENIED -> R.string.error_no_access
    this is IllegalStateException -> R.string.error_signed_out
    else -> R.string.error_generic
}
