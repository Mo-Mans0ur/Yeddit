package com.example.yeddit.profilesettings

import com.example.yeddit.AppSoftAccent
import com.example.yeddit.AppButton
import com.example.yeddit.AppSurface
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.yeddit.R
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign
import com.example.yeddit.AppAccent
import com.example.yeddit.ui.feed.components.ForumBg
import com.example.yeddit.ui.photos.ProfilePhotos
import com.example.yeddit.ui.photos.UriImage

@Composable
fun ProfileScreen(
    profile: ProfileData?,
    onEditProfileClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    followerCount: Int = 0,
    followingCount: Int = 0,
    onFollowersClick: () -> Unit = {},
    onFollowingClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    // Optional: fills the Posts (0) / Comments (1) tab with the user's real content
    tabContent: (LazyListScope.(tab: Int) -> Unit)? = null
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // kept while a post is open
    val tabs = listOf(com.example.yeddit.auth.appText("Posts", "Gönderiler"), com.example.yeddit.auth.appText("Comments", "Yorumlar"))

    if (profile == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = com.example.yeddit.auth.appText("Profile not available. Please log in.", "Profil kullanılamıyor. Lütfen giriş yapın."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val userId = "session-${profile.userId}"
    LazyColumn(modifier = modifier.fillMaxSize().background(ForumBg)) {
        item {
            Text(
                com.example.yeddit.auth.appText("My Profile", "Profilim"),
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            )
        }
        item { ProfileHeader(ProfilePhotos.avatar(userId), ProfilePhotos.cover(userId)) }
        item {
            ProfileActions(
                onEditProfileClick = onEditProfileClick,
                onSettingsClick = onSettingsClick
            )
        }
        item { ProfileInfo(profile) }
        item {
            FollowStats(
                followerCount = followerCount,
                followingCount = followingCount,
                onFollowersClick = onFollowersClick,
                onFollowingClick = onFollowingClick,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
        item { Spacer(Modifier.height(24.dp)) }
        item {
            // Makes the tab indicator line use the accent color
            MaterialTheme(
                colorScheme = MaterialTheme.colorScheme.copy(primary = AppAccent)
            ) {
                TabRow(selectedTabIndex = selectedTab, containerColor = ForumBg) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            selectedContentColor = AppAccent,
                            unselectedContentColor = AppAccent,
                            text = { Text(title) }
                        )
                    }
                }
            }
        }
        if (tabContent != null) tabContent(selectedTab) else item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = com.example.yeddit.auth.appText(if (selectedTab == 0) "No posts yet" else "No comments yet", if (selectedTab == 0) "Henüz gönderi yok" else "Henüz yorum yok"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Department and class with the graduation cap icon
@Composable
internal fun DepartmentLine(text: String, showIcon: Boolean = true) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (showIcon) {
            Icon(
                painterResource(R.drawable.campus_ic_graduation),
                contentDescription = null,
                tint = AppAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProfileInfo(profile: ProfileData) {
    // "Computer Engineering · Class of 2028", skipping whichever part is empty
    val academicInfo = listOf(profile.department, profile.classInfo)
        .filter { it.isNotBlank() }
        .joinToString(" · ")

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = profile.fullName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "@${profile.username}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (profile.isPrivate) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = com.example.yeddit.auth.appText("Private account", "Gizli hesap"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (academicInfo.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            DepartmentLine(academicInfo)
        }

        Spacer(Modifier.height(12.dp))
        if (profile.bio.isBlank()) {
            Text(
                text = com.example.yeddit.auth.appText("No biography yet.", "Henüz biyografi yok."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(text = profile.bio, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun FollowStats(
    followerCount: Int,
    followingCount: Int,
    onFollowersClick: () -> Unit,
    onFollowingClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)

    Row(
        modifier = modifier
            // as wide as two of the longer label, so the divider sits in the middle
            .width(IntrinsicSize.Max)
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(AppSurface)
            .border(1.dp, AppAccent, shape)
    ) {
        FollowStatItem(followerCount, com.example.yeddit.auth.appText("Followers", "Takipçi"), onFollowersClick, Modifier.weight(1f))
        // thin divider between the two halves
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(AppAccent)
        )
        FollowStatItem(followingCount, com.example.yeddit.auth.appText("Following", "Takip edilen"), onFollowingClick, Modifier.weight(1f))
    }
}

@Composable
private fun FollowStatItem(
    count: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = AppAccent,
            textAlign = TextAlign.Center
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = AppAccent,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ProfileHeader(avatarUri: String?, coverUri: String?) {
    val avatarSize = 88.dp

    Box(modifier = Modifier.fillMaxWidth()) {
        // Cover photo from the gallery, plain color until one is picked
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(AppButton)
        ) { if (coverUri != null) UriImage(coverUri, null, Modifier.fillMaxSize()) }

        // Profile picture: bottom-left of the banner, overlapping its lower edge
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp)
                .offset(y = avatarSize / 2)
                .size(avatarSize)
                .clip(CircleShape)
                .background(AppSoftAccent)
                .border(3.dp, ForumBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (avatarUri != null) UriImage(avatarUri, com.example.yeddit.auth.appText("Profile picture", "Profil fotoğrafı"), Modifier.fillMaxSize().padding(3.dp).clip(CircleShape))
            else Icon(
                imageVector = Icons.Default.Person,
                contentDescription = com.example.yeddit.auth.appText("Profile picture", "Profil fotoğrafı"),
                modifier = Modifier.size(48.dp),
                tint = AppAccent
            )
        }
    }
}

@Composable
private fun ProfileActions(
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onEditProfileClick,
            colors = ButtonDefaults.outlinedButtonColors(containerColor = AppSurface, contentColor = AppAccent),
            border = BorderStroke(1.dp, AppAccent.copy(alpha = 0.25f))
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(com.example.yeddit.auth.appText("Edit profile", "Profili düzenle"))
        }
        Spacer(Modifier.width(8.dp))
        // Only the gear, in a white circle (Figma)
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(AppSurface)
                .border(1.dp, AppAccent.copy(alpha = 0.25f), CircleShape)
                .clickable(onClick = onSettingsClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = com.example.yeddit.auth.appText("Settings", "Ayarlar"),
                tint = AppAccent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    MaterialTheme {
        ProfileScreen(
            profile = ProfileData(
                userId = 1,
                fullName = "Demo Student",
                email = "demo@std.yeditepe.edu.tr",
                department = "Computer Engineering",
                classInfo = "Class of 2028",
                bio = "Coffee, cats and Kotlin.",
                isPrivate = true
            ),
            followerCount = 2,
            followingCount = 2
        )
    }
}