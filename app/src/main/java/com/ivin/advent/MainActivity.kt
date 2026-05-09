package com.ivin.advent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.firebase.database.FirebaseDatabase
import com.ivin.advent.navigation.AppNavHost
import com.ivin.advent.ui.theme.AdventTheme



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable offline persistence for Firebase Realtime Database
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        } catch (e: Exception) {
            // Persistence must be set before any other usage of the database
            // If it's already been initialized, this might throw an exception
        }

        enableEdgeToEdge()
        setContent {
            AdventTheme {
                AppNavHost()
            }
        }
    }
}
