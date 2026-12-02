
package com.example.yeddit.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.yeddit.LoginSuccessScreen
import com.example.yeddit.auth.session.SessionManager

@Composable
fun AuthNavigation(
    modifier: Modifier = Modifier
) {

    // Controls navigation between screens
    val navController = rememberNavController()

    // Retrieves the shared session manager
    val sessionManager = SessionManager.instance

    // Determines the starting screen based on the saved session
    val startDestination = remember {

        if (sessionManager.isLoggedIn) {

            AuthDestination.Home.name

        } else {

            AuthDestination.Welcome.name
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {

        // Welcome screen
        composable(
            route = AuthDestination.Welcome.name
        ) {

            WelcomeScreen(

                onSignInClick = {

                    navController.navigate(
                        AuthDestination.Login.name
                    )
                },

                onCreateAccountClick = {

                    navController.navigate(
                        AuthDestination.Register.name
                    )
                }
            )
        }

        // Login screen
        composable(
            route = AuthDestination.Login.name
        ) {

            val loginViewModel: LoginViewModel = viewModel()

            LoginScreen(
                viewModel = loginViewModel,

                // Navigates to Home after successful login
                onLoginSuccess = {

                    navController.navigate(
                        AuthDestination.Home.name
                    ) {

                        popUpTo(
                            AuthDestination.Welcome.name
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onBackClick = {

                    navController.popBackStack()
                },

                onForgotPasswordClick = {

                    navController.navigate(
                        AuthDestination.ForgotPassword.name
                    )
                },

                onCreateAccountClick = {

                    navController.navigate(
                        AuthDestination.Register.name
                    )
                }
            )
        }

        // Register screen
        composable(
            route = AuthDestination.Register.name
        ) {

            val registerViewModel: RegisterViewModel = viewModel()

            RegisterScreen(
                viewModel = registerViewModel,

                // Navigates to Login after regular registration
                onRegisterSuccess = {

                    navController.navigate(
                        AuthDestination.Login.name
                    ) {

                        popUpTo(
                            AuthDestination.Welcome.name
                        ) {
                            inclusive = false
                        }

                        launchSingleTop = true
                    }
                },

                // Navigates directly to Home after Google authentication
                onGoogleSignInSuccess = {

                    navController.navigate(
                        AuthDestination.Home.name
                    ) {

                        popUpTo(
                            AuthDestination.Welcome.name
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                // Navigates to Login when Sign In is clicked
                onSignInClick = {

                    navController.navigate(
                        AuthDestination.Login.name
                    ) {

                        popUpTo(
                            AuthDestination.Welcome.name
                        ) {
                            inclusive = false
                        }

                        launchSingleTop = true
                    }
                },

                onBackClick = {

                    navController.popBackStack()
                }
            )
        }

        // Forgot password screen
        composable(
            route = AuthDestination.ForgotPassword.name
        ) {

            val forgotPasswordViewModel:
                    ForgotPasswordViewModel = viewModel()

            ForgotPasswordScreen(
                viewModel = forgotPasswordViewModel,

                onBackClick = {

                    navController.popBackStack()
                },

                onSignInClick = {

                    navController.popBackStack()
                }
            )
        }

        // Temporary Home screen after successful authentication
        composable(
            route = AuthDestination.Home.name
        ) {

            LoginSuccessScreen(
                sessionManager = sessionManager,

                onLogoutClick = {

                    // Clears the in-memory and saved session
                    sessionManager.clearSession()

                    // Returns the user to the Welcome screen
                    navController.navigate(
                        AuthDestination.Welcome.name
                    ) {

                        // Removes previous screens from the back stack
                        popUpTo(navController.graph.id) {

                            inclusive = true
                        }

                        // Prevents duplicate Welcome screens
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
