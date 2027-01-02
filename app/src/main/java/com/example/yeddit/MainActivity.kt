
package com.example.yeddit

import androidx.core.view.WindowCompat
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import android.content.res.Configuration
import com.example.yeddit.ui.theme.AppTheme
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

        val phoneIsDark = resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        AppTheme.load(applicationContext, phoneIsDark)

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

            // Dark status bar icons on the light theme, light icons on the dark one
            val isDark = AppTheme.isDark
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).run {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }

            YedditTheme {

                Scaffold(
                    modifier = Modifier.fillMaxSize(),

                    containerColor = AuthColors.Background,

                    contentColor = MaterialTheme.colorScheme.onBackground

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
