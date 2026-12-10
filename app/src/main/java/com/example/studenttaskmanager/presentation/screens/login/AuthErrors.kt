package com.example.studenttaskmanager.presentation.screens.login

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

// Turns a Firebase error into a message for the user. We never show e.message:
// it is long, technical English text from Firebase.
fun Throwable.toAuthMessage(): String = when (this) {
    // Must come first: WeakPassword is a special kind of InvalidCredentials
    is FirebaseAuthWeakPasswordException -> "Password is too weak. Use at least 6 characters."
    is FirebaseAuthUserCollisionException -> "This email already has an account. Try Sign in."
    is FirebaseAuthInvalidUserException -> "Wrong email or password."
    is FirebaseAuthInvalidCredentialsException ->
        if (errorCode == "ERROR_INVALID_EMAIL") "This email address is not valid."
        else "Wrong email or password."
    is FirebaseNetworkException -> "No connection. Check your internet and try again."
    is FirebaseTooManyRequestsException -> "Too many attempts. Wait a minute and try again."
    else -> "Something went wrong. Try again."
}
