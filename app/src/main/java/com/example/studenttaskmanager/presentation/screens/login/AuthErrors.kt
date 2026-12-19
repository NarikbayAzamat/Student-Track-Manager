package com.example.studenttaskmanager.presentation.screens.login

import androidx.annotation.StringRes
import com.example.studenttaskmanager.R
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

// Turns a Firebase Auth error into a short message from strings.xml.
// We never show e.message: it is long, technical English text.
@StringRes
fun Throwable.toAuthMessageRes(): Int = when (this) {
    // Must come first: WeakPassword is a special kind of InvalidCredentials
    is FirebaseAuthWeakPasswordException -> R.string.error_password_short
    is FirebaseAuthUserCollisionException -> R.string.error_email_taken
    is FirebaseAuthInvalidUserException -> R.string.error_wrong_credentials
    is FirebaseAuthInvalidCredentialsException ->
        if (errorCode == "ERROR_INVALID_EMAIL") R.string.error_email_invalid else R.string.error_wrong_credentials
    is FirebaseNetworkException -> R.string.error_no_internet
    is FirebaseTooManyRequestsException -> R.string.error_too_many_requests
    else -> R.string.error_generic
}
