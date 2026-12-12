package com.example.yeddit.profilesettings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.yeddit.AppAccent

@Composable
fun EditProfileScreen(
    onBackClick: () -> Unit = {},
    onChangePhotoClick: () -> Unit = {},
    onChangeNameClick: () -> Unit = {},
    onDepartmentClick: () -> Unit = {},
    onBiographyClick: () -> Unit = {},
    onBackgroundClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    EditScaffold(onBackClick, modifier) {
        EditScreenTitle("Edit Profile")

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clickable(onClick = onChangePhotoClick)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color(0xFFE8D5D8)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Profile picture",
                        tint = AppAccent,
                        modifier = Modifier.size(64.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AppAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Change profile photo",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Change Profile Photo",
                color = AppAccent,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .clickable(onClick = onChangePhotoClick)
                    .padding(8.dp)
            )

            Spacer(Modifier.height(32.dp))
            EditProfileRow(Icons.Outlined.Person, "Change Name", onChangeNameClick)
            Spacer(Modifier.height(16.dp))
            EditProfileRow(Icons.Outlined.AccountBox, "Department / Class Info", onDepartmentClick)
            Spacer(Modifier.height(16.dp))
            EditProfileRow(Icons.Outlined.Create, "Add Biography", onBiographyClick)
            Spacer(Modifier.height(16.dp))
            EditProfileRow(Icons.Outlined.Star, "Change Background", onBackgroundClick)
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun EditProfileScreenPreview() {
    MaterialTheme { EditProfileScreen() }
}