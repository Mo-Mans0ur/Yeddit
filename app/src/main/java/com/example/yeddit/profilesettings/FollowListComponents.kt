package com.example.yeddit.profilesettings

import com.example.yeddit.AppSoftAccent
import com.example.yeddit.AppButton
import com.example.yeddit.AppSurface
import androidx.compose.ui.res.painterResource
import com.example.yeddit.R
import com.example.yeddit.BackButtonArrow
import com.example.yeddit.BackButtonRed
import com.example.yeddit.ui.feed.components.ForumAvatar
import com.example.yeddit.auth.sampleText
import com.example.yeddit.auth.appText
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yeddit.AppAccent
import com.example.yeddit.AppBackground

data class FollowUser(
    val id: Int,
    val name: String,
    val department: String,
    val username: String,
    val isFollowing: Boolean = false,
    val userId: String = ""
)

// Sample data for previews and manual testing only
internal val sampleFollowers = listOf(
    FollowUser(1, "Mert Demir", "Computer Engineering", "mertdemir", isFollowing = false),
    FollowUser(2, "Zeynep Kaya", "Psychology", "zeynepkaya", isFollowing = true)
)

internal val sampleFollowing = listOf(
    FollowUser(2, "Zeynep Kaya", "Psychology", "zeynepkaya", isFollowing = true),
    FollowUser(3, "Ece Şahin", "Architecture", "ecesahin", isFollowing = true)
)

@Composable
internal fun FollowListScreen(
    title: String,
    headerText: String,
    username: String,
    searchPlaceholder: String,
    emptyText: String,
    users: List<FollowUser>,
    buttonLabel: (FollowUser) -> String,
    onBackClick: () -> Unit,
    onButtonClick: (FollowUser) -> Unit,
    onUserClick: (FollowUser) -> Unit = {},
    ownerName: String = "",
    ownerId: String? = null,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(users, query) {
        if (query.isBlank()) users
        else users.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.username.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        FollowTopBar(title = title, onBackClick = onBackClick)

        // Header and search stay above the list, so typing never loses focus
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FollowAvatar(ownerName, ownerId)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = headerText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "@$username",
                        style = MaterialTheme.typography.bodySmall,
                        color = EditMutedText
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(searchPlaceholder, color = EditMutedText) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = AppAccent)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = AppSurface,
                    unfocusedContainerColor = AppSurface,
                    focusedBorderColor = AppAccent,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = AppAccent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (users.isEmpty()) emptyText else appText("No results", "Sonuç yok"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = EditMutedText
                        )
                    }
                }
            }
            items(filtered, key = { it.id }) { user ->
                FollowUserRow(
                    user = user,
                    buttonText = buttonLabel(user),
                    onButtonClick = { onButtonClick(user) },
                    onUserClick = { onUserClick(user) }
                )
            }
        }
    }
}

@Composable
private fun FollowTopBar(title: String, onBackClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledIconButton(
                onClick = onBackClick,
                modifier = Modifier.size(36.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = BackButtonRed,
                    contentColor = BackButtonArrow
                )
            ) {
                Icon(painterResource(R.drawable.campus_ic_chevron_left), contentDescription = appText("Back", "Geri"))
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        HorizontalDivider(thickness = 1.dp, color = AppAccent.copy(alpha = 0.4f))
    }
}

@Composable
private fun FollowAvatar(name: String, userId: String?) {
    if (name.isNotBlank()) {
        ForumAvatar(name, Modifier.size(48.dp), userId)
        return
    }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(AppSoftAccent),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Person,
            contentDescription = null,
            tint = AppAccent,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun FollowUserRow(
    user: FollowUser,
    buttonText: String,
    onButtonClick: () -> Unit,
    onUserClick: () -> Unit
) {
    Card(
        onClick = onUserClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FollowAvatar(user.name, user.userId)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sampleText(user.name),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = sampleText(user.department),
                    style = MaterialTheme.typography.labelMedium,
                    color = EditMutedText
                )
                Text(
                    text = "@${user.username}",
                    style = MaterialTheme.typography.labelMedium,
                    color = AppAccent
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onButtonClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppButton,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(buttonText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}