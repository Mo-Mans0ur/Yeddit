package com.example.yeddit.profilesettings

import com.example.yeddit.auth.appText
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun BiographyScreen(
    initialBio: String = "",
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (bio: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val maxLength = ProfileValidator.MAX_BIO_LENGTH
    var bio by remember { mutableStateOf(initialBio) }

    EditScaffold(onBackClick, modifier.imePadding()) {
        EditScreenTitle(appText("Biography", "Biyografi"))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            EditSectionHeading(
                title = appText("Describe yourself in a few sentences", "Kendini birkaç cümleyle anlat"),
                description = appText("Share your interests and the things that make you who you are with people who visit your profile.", "İlgi alanlarını ve seni sen yapan şeyleri profilini ziyaret edenlerle paylaş.")
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = appText("Your biography", "Biyografin"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
            EditRoundedField(
                value = bio,
                onValueChange = { if (it.length <= maxLength) bio = it },
                placeholder = appText("Tell us a bit about yourself...", "Biraz kendinden bahset..."),
                singleLine = false,
                modifier = Modifier.height(160.dp)
            )
            Text(
                text = "${bio.length} / $maxLength",
                style = MaterialTheme.typography.labelSmall,
                color = EditMutedText,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            )
            EditErrorText(errorMessage)
        }

        Text(
            text = appText("Your biography is visible to everyone on your profile.", "Biyografin profilinde herkese görünür."),
            style = MaterialTheme.typography.labelSmall,
            color = EditMutedText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
        EditPrimaryButton(
            text = appText("Save", "Kaydet"),
            onClick = { onSaveClick(bio) },
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun BiographyScreenPreview() {
    MaterialTheme { BiographyScreen() }
}