package com.example.studenttaskmanager

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.presentation.navigation.AppNavigation
import com.example.studenttaskmanager.presentation.navigation.Routes
import com.example.studenttaskmanager.presentation.theme.StudentTaskManagerTheme
import org.koin.android.ext.android.inject

// Logs every lifecycle step, to see in Logcat what happens on rotation.
// Filter Logcat by "MainActivity|ViewModel" to see these lines together with the ViewModel logs.
class MainActivity : ComponentActivity() {

    // Koin gives the repository (an Activity is created by Android, so we use inject())
    private val authRepository: AuthRepository by inject()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        enableEdgeToEdge()
        // Session: Firebase remembers the user, so a signed-in user goes straight to the list
        val startDestination =
            if (authRepository.currentUserId != null) Routes.TASK_LIST else Routes.LOGIN
        setContent {
            StudentTaskManagerTheme {
                AppNavigation(startDestination = startDestination)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}
