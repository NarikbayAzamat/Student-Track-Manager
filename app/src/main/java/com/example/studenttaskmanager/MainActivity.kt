package com.example.studenttaskmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.studenttaskmanager.presentation.app.StudentTaskManagerApp

// The only Activity of the app. It only shows the Compose UI;
// navigation, theme and the start screen are decided in StudentTaskManagerApp / MainViewModel.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()          // draw behind the status and navigation bars
        setContent {
            StudentTaskManagerApp()
        }
    }
}
