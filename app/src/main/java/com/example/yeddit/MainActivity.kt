
package com.example.yeddit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.yeddit.auth.AuthColors
import com.example.yeddit.auth.AuthNavigation
import com.example.yeddit.auth.session.SessionManager
import com.example.yeddit.auth.session.SessionStorage
import com.example.yeddit.ui.theme.YedditTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        val sessionStorage = SessionStorage(
            context = applicationContext
        )

        SessionManager.instance.initialize(
            storage = sessionStorage
        )

        enableEdgeToEdge(

            statusBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            ),

            navigationBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            )
        )

        setContent {

            YedditTheme {

                Scaffold(
                    modifier = Modifier.fillMaxSize(),

                    containerColor = AuthColors.Background

                ) { innerPadding ->

                    AuthNavigation(
                        // consumeWindowInsets: inner screens that add their own
                        // status bar padding don't get it twice
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
            }
        }
    }
}
