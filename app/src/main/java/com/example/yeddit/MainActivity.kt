
package com.example.yeddit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.yeddit.auth.AuthNavigation
import com.example.yeddit.auth.session.SessionManager
import com.example.yeddit.auth.session.SessionStorage
import com.example.yeddit.ui.theme.YedditTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        // Creates persistent session storage
        val sessionStorage = SessionStorage(
            context = applicationContext
        )

        // Initializes the shared session manager
        // and restores any previously saved user
        SessionManager.instance.initialize(
            storage = sessionStorage
        )

        enableEdgeToEdge()

        setContent {

            YedditTheme {

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    // Starts the authentication navigation
                    AuthNavigation(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
