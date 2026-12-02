
package com.example.yeddit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.yeddit.auth.session.SessionManager

@Composable
fun LoginSuccessScreen(
    modifier: Modifier = Modifier,
    sessionManager: SessionManager = SessionManager.instance,
    onLogoutClick: () -> Unit = {}
) {

    // Observes the authenticated user
    val currentUser by sessionManager.currentUser.collectAsState()

    // Prevents repeated logout requests
    var isLoggingOut by remember {
        mutableStateOf(false)
    }

    val user = currentUser

    // Returns to Welcome if no active session exists
    LaunchedEffect(user) {

        if (user == null && !isLoggingOut) {

            isLoggingOut = true

            onLogoutClick()
        }
    }

    // Avoids displaying an error during logout
    if (user == null || isLoggingOut) {
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement = Arrangement.Center,

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Login Successful!",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome, ${user.fullName}!",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Displays authenticated user information
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Authenticated User",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "User ID",
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    text = user.id.toString(),
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider()

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Full Name",
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider()

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Email Address",
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Session active",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Clears the session through the navigation callback
        Button(
            onClick = {

                if (!isLoggingOut) {

                    isLoggingOut = true

                    onLogoutClick()
                }
            },

            enabled = !isLoggingOut,

            modifier = Modifier.fillMaxWidth()
        ) {

            Text(text = "Logout")
        }
    }
}
