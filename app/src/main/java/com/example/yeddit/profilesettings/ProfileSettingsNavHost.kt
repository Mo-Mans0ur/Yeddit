package com.example.yeddit.profilesettings

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private object Routes {
    const val PROFILE = "ps_profile"
    const val SETTINGS = "ps_settings"
    const val MY_ACCOUNT = "ps_my_account"
    const val PRIVACY = "ps_privacy"
    const val NOTIFICATIONS = "ps_notifications"
    const val EDIT_PROFILE = "ps_edit_profile"
    const val CHANGE_NAME = "ps_change_name"
    const val DEPARTMENT = "ps_department"
    const val BIOGRAPHY = "ps_biography"
    const val BACKGROUND = "ps_background"
    const val CHANGE_PASSWORD = "ps_change_password"
}

@Composable
fun ProfileSettingsNavHost(
    onLogout: () -> Unit = {},
    onChangeAccount: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(),
    // Optional app navigation bar, shown only on the main profile page
    bottomBar: @Composable () -> Unit = {},
    profileTabContent: (androidx.compose.foundation.lazy.LazyListScope.(Int) -> Unit)? = null
) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile

    // After a successful save, go back one screen
    LaunchedEffect(state.saveCompleted) {
        if (state.saveCompleted) {
            navController.popBackStack()
            viewModel.consumeSaveCompleted()
        }
    }

    val back: () -> Unit = { navController.popBackStack() }
    // Clears an old error message before opening a screen
    val open: (String) -> Unit = { route ->
        viewModel.clearError()
        navController.navigate(route)
    }

    NavHost(
        navController = navController,
        startDestination = Routes.PROFILE,
        modifier = modifier
    ) {
        composable(Routes.PROFILE) {
            Box(Modifier.fillMaxSize()) {
                ProfileScreen(
                    profile = profile,
                    onEditProfileClick = { open(Routes.EDIT_PROFILE) },
                    onSettingsClick = { open(Routes.SETTINGS) },
                    tabContent = profileTabContent
                )
                Box(Modifier.align(Alignment.BottomCenter)) { bottomBar() }
            }
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBackClick = back,
                onMyAccountClick = { open(Routes.MY_ACCOUNT) },
                onNotificationPreferencesClick = { open(Routes.NOTIFICATIONS) },
                onChangeAccountClick = onChangeAccount,
                onLogoutClick = onLogout
            )
        }

        composable(Routes.MY_ACCOUNT) {
            MyAccountScreen(
                onBackClick = back,
                onChangePasswordClick = { open(Routes.CHANGE_PASSWORD) },
                onPrivacySettingClick = { open(Routes.PRIVACY) }
            )
        }

        composable(Routes.CHANGE_PASSWORD) {
            ChangePasswordScreen(onBackClick = back)
        }

        composable(Routes.PRIVACY) {
            PrivacySettingsScreen(
                initialPrivate = profile?.isPrivate ?: false,
                onBackClick = back,
                onPrivacyChanged = viewModel::updatePrivacy
            )
        }

        composable(Routes.NOTIFICATIONS) {
            NotificationPreferencesScreen(onBackClick = back)
        }

        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(
                onBackClick = back,
                onChangeNameClick = { open(Routes.CHANGE_NAME) },
                onDepartmentClick = { open(Routes.DEPARTMENT) },
                onBiographyClick = { open(Routes.BIOGRAPHY) },
                onBackgroundClick = { open(Routes.BACKGROUND) }
            )
        }

        composable(Routes.CHANGE_NAME) {
            ChangeNameScreen(
                currentName = profile?.fullName ?: "",
                errorMessage = state.errorMessage,
                onBackClick = back,
                onConfirmClick = viewModel::updateName
            )
        }

        composable(Routes.DEPARTMENT) {
            DepartmentClassScreen(
                initialClassInfo = profile?.classInfo ?: "",
                initialDepartment = profile?.department ?: "",
                errorMessage = state.errorMessage,
                onBackClick = back,
                onConfirmClick = viewModel::updateDepartmentAndClass
            )
        }

        composable(Routes.BIOGRAPHY) {
            BiographyScreen(
                initialBio = profile?.bio ?: "",
                errorMessage = state.errorMessage,
                onBackClick = back,
                onSaveClick = viewModel::updateBio
            )
        }

        composable(Routes.BACKGROUND) {
            ChangeBackgroundScreen(onBackClick = back)
        }
    }
}