package com.example.yeddit.ui.feed.components
import com.example.yeddit.auth.appText
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.yeddit.R
@Composable
fun LikeButton(likeCount: Int, likedByMe: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            if (likedByMe) Text("♥", color = ForumWine, style = MaterialTheme.typography.titleLarge)
            else ForumIcon(R.drawable.yeddit_ic_heart, appText("Like", "Beğen"))
            Text(likeCount.toString(), color = ForumInk)
        }
    }
}
