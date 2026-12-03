package com.example.yeddit

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.yeddit.campus.CampusHomeScreen
import com.example.yeddit.ui.theme.YedditTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Light background in the design -> dark status bar icons
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            YedditTheme {
                // Temporary: opens the campus screens directly until the
                // shared navigation (login -> home tabs) is merged.
                CampusHomeScreen()
            }
        }
    }
}
