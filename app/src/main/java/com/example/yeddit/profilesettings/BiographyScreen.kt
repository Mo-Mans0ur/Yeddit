package com.example.yeddit.profilesettings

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
        EditScreenTitle("Biography")

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            EditSectionHeading(
                title = "Describe yourself in a few sentences",
                description = "Share your interests and the things that make you who you are with people who visit your profile."
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Your biography",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
            EditRoundedField(
                value = bio,
                onValueChange = { if (it.length <= maxLength) bio = it },
                placeholder = "Tell us a bit about yourself...",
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
            text = "Your biography is visible to everyone on your profile.",
            style = MaterialTheme.typography.labelSmall,
            color = EditMutedText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
        EditPrimaryButton(
            text = "Save",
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