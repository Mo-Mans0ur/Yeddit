package com.example.yeddit.profilesettings

import java.io.IOException
import com.example.yeddit.auth.network.RemoteAuthRepository
import com.example.yeddit.ui.goBackOnce
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import com.example.yeddit.data.repository.DemoRepositories
import com.example.yeddit.data.repository.UserProfile
import com.example.yeddit.ui.photos.ProfilePhotos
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
    const val FOLLOWERS = "ps_followers"
    const val FOLLOWING = "ps_following"
}

@Composable
fun ProfileSettingsNavHost(
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(),
    // Optional app navigation bar, shown only on the main profile page
    bottomBar: @Composable () -> Unit = {},
    profileTabContent: (androidx.compose.foundation.lazy.LazyListScope.(Int) -> Unit)? = null,
    followers: List<FollowUser> = emptyList(),
    following: List<FollowUser> = emptyList(),
    onToggleFollow: (FollowUser) -> Unit = {},
    onUnfollow: (FollowUser) -> Unit = {},
    onOpenProfile: (String) -> Unit = {},
    startInSettings: Boolean = false,
    onExit: () -> Unit = {},
) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile

    // Photos are stored per account, with the same id as in posts and comments
    val photoOwner = "session-${profile?.userId}"

    // Other accounts see the current name and biography
    LaunchedEffect(profile) {
        if (profile != null) DemoRepositories.social.updateAccount(profile.toUserProfile())
    }

    // After a successful save, go back one screen
    LaunchedEffect(state.saveCompleted) {
        if (state.saveCompleted) {
            navController.popBackStack()
            viewModel.consumeSaveCompleted()
        }
    }

    val back: () -> Unit = {
        if (startInSettings && navController.currentDestination?.route == Routes.SETTINGS) {
            onExit()
        } else {
            navController.goBackOnce()
        }
    }
    // Clears an old error message before opening a screen
    val open: (String) -> Unit = { route ->
        viewModel.clearError()
        navController.navigate(route)
    }

    NavHost(
        navController = navController,
        startDestination = if (startInSettings) Routes.SETTINGS else Routes.PROFILE,
        modifier = modifier
    ) {
        composable(Routes.PROFILE) {
            Box(Modifier.fillMaxSize()) {
                ProfileScreen(
                    profile = profile,
                    onEditProfileClick = { open(Routes.EDIT_PROFILE) },
                    onSettingsClick = { open(Routes.SETTINGS) },
                    followerCount = followers.size,
                    followingCount = following.size,
                    onFollowersClick = { open(Routes.FOLLOWERS) },
                    onFollowingClick = { open(Routes.FOLLOWING) },
                    tabContent = profileTabContent
                )
                Box(Modifier.align(Alignment.BottomCenter)) { bottomBar() }
            }
        }

        composable(Routes.FOLLOWERS) {
            FollowersScreen(
                username = profile?.username ?: "",
                followers = followers,
                onBackClick = back,
                onToggleFollowClick = onToggleFollow,
                onUserClick = { onOpenProfile(it.userId) },
                ownerName = profile?.fullName ?: "",
                ownerId = photoOwner
            )
        }

        composable(Routes.FOLLOWING) {
            FollowingScreen(
                username = profile?.username ?: "",
                following = following,
                onBackClick = back,
                onUnfollowClick = onUnfollow,
                onUserClick = { onOpenProfile(it.userId) },
                ownerName = profile?.fullName ?: "",
                ownerId = photoOwner
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBackClick = back,
                onMyAccountClick = { open(Routes.MY_ACCOUNT) },
                onNotificationPreferencesClick = { open(Routes.NOTIFICATIONS) },
                onLogoutClick = onLogout
            )
        }

        composable(Routes.MY_ACCOUNT) {
            MyAccountScreen(
                onBackClick = back,
                onChangePasswordClick = { open(Routes.CHANGE_PASSWORD) },
                onPrivacySettingClick = { open(Routes.PRIVACY) })
        }

        composable(Routes.CHANGE_PASSWORD) {
            ChangePasswordScreen(
                onBackClick = back,
                onConfirm = { current, new -> changePassword(profile?.email.orEmpty(), current, new) }
            )
        }

        composable(Routes.PRIVACY) {
            PrivacySettingsScreen(
                initialPrivate = profile?.isPrivate ?: false,
                onBackClick = back,
                onConfirmClick = { viewModel.updatePrivacy(it); back() }
            )
        }

        composable(Routes.NOTIFICATIONS) {
            NotificationPreferencesScreen(onBackClick = back)
        }

        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(
                onBackClick = back,
                photoUri = ProfilePhotos.avatar(photoOwner),
                onPhotoChanged = { ProfilePhotos.setAvatar(photoOwner, it) },
                onChangeNameClick = { open(Routes.CHANGE_NAME) },
                onDepartmentClick = { open(Routes.DEPARTMENT) },
                onBiographyClick = { open(Routes.BIOGRAPHY) },
                onBackgroundClick = { open(Routes.BACKGROUND) })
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
            ChangeBackgroundScreen(
                onBackClick = back,
                currentUri = ProfilePhotos.cover(photoOwner),
                onSaveClick = { ProfilePhotos.setCover(photoOwner, it); back() })
        }
    }
}

// Returns an error message, or null when the password was changed
private suspend fun changePassword(email: String, current: String, new: String): String? = try {
    if (RemoteAuthRepository().changePassword(email, current, new)) null
    else "Current password is not correct"
} catch (e: IOException) {
    "Could not connect to the server"
}

// The account as other users see it. Department and biography come from Edit Profile.
fun ProfileData.toUserProfile() = UserProfile(
    id = "session-$userId",
    name = fullName,
    username = username,
    department = listOf(department, classInfo).filter { it.isNotBlank() }.joinToString(" · "),
    bio = bio
)
