package com.example.yeddit.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.yeddit.R

@Composable
fun GoogleAccountSelector(
    onAccountSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    selectedLanguage: AuthLanguage = AuthLanguage.EN
) {

    // Determines the current language
    val isEnglish = selectedLanguage == AuthLanguage.EN

    // Manrope font family
    val manrope = remember {
        FontFamily(
            Font(
                R.font.manrope_medium,
                FontWeight.Medium
            ),
            Font(
                R.font.manrope_bold,
                FontWeight.Bold
            ),
            Font(
                R.font.manrope_extrabold,
                FontWeight.ExtraBold
            )
        )
    }

    // Hanken Grotesk font family
    val hankenGrotesk = remember {
        FontFamily(
            Font(
                R.font.hanken_grotesk_regular,
                FontWeight.Normal
            ),
            Font(
                R.font.hanken_grotesk_medium,
                FontWeight.Medium
            )
        )
    }

    // Custom Google account selection dialog
    Dialog(
        onDismissRequest = onDismiss,

        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),

            shape = RoundedCornerShape(24.dp),

            color = AuthColors.Surface,

            shadowElevation = 8.dp
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = 20.dp,
                        vertical = 24.dp
                    ),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                // Existing Google logo asset
                Image(
                    painter = painterResource(
                        id = R.drawable.google_logo
                    ),

                    contentDescription = "Google",

                    contentScale = ContentScale.Fit,

                    modifier = Modifier.size(40.dp)
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                // Dialog heading
                Text(
                    text = if (isEnglish) {
                        "Choose an account"
                    } else {
                        "Bir hesap seçin"
                    },

                    style = TextStyle(
                        fontFamily = manrope,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        color = AuthColors.HeadingText
                    ),

                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                // Supporting description
                Text(
                    text = if (isEnglish) {
                        "to continue to Yeddit"
                    } else {
                        "Yeddit'e devam etmek için"
                    },

                    style = TextStyle(
                        fontFamily = manrope,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = AuthColors.FooterText
                    ),

                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                HorizontalDivider(
                    thickness = 1.dp,
                    color = AuthColors.LanguageBorder
                )

                // Valid Yeditepe demo account
                GoogleAccountItem(
                    accountName = if (isEnglish) {
                        "Demo Student"
                    } else {
                        "Demo Öğrenci"
                    },

                    email = "demo@std.yeditepe.edu.tr",

                    avatarInitial = "D",

                    avatarColor = AuthColors.Primary,

                    manrope = manrope,

                    hankenGrotesk = hankenGrotesk,

                    onClick = {
                        onAccountSelected(
                            "demo@std.yeditepe.edu.tr"
                        )
                    }
                )

                HorizontalDivider(
                    thickness = 1.dp,
                    color = AuthColors.LanguageBorder
                )

                // Personal account used to test email restrictions
                GoogleAccountItem(
                    accountName = if (isEnglish) {
                        "Personal Account"
                    } else {
                        "Kişisel Hesap"
                    },

                    email = "student@gmail.com",

                    avatarInitial = if (isEnglish) {
                        "P"
                    } else {
                        "K"
                    },

                    avatarColor = Color(0xFF4285F4),

                    manrope = manrope,

                    hankenGrotesk = hankenGrotesk,

                    onClick = {
                        onAccountSelected(
                            "student@gmail.com"
                        )
                    }
                )

                HorizontalDivider(
                    thickness = 1.dp,
                    color = AuthColors.LanguageBorder
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                // Clearly identifies the simulated authentication
                Text(
                    text = if (isEnglish) {
                        "Simulated Google authentication"
                    } else {
                        "Simüle edilmiş Google kimlik doğrulaması"
                    },

                    style = TextStyle(
                        fontFamily = manrope,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = AuthColors.FooterText
                    ),

                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // Cancel button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            role = Role.Button,
                            onClick = onDismiss
                        )
                        .padding(vertical = 14.dp),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = if (isEnglish) {
                            "Cancel"
                        } else {
                            "İptal"
                        },

                        style = TextStyle(
                            fontFamily = manrope,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = AuthColors.PrimaryText
                        )
                    )
                }
            }
        }
    }
}

// Reusable Google account row
@Composable
private fun GoogleAccountItem(
    accountName: String,
    email: String,
    avatarInitial: String,
    avatarColor: Color,
    manrope: FontFamily,
    hankenGrotesk: FontFamily,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(
                horizontal = 4.dp,
                vertical = 16.dp
            ),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        // Account avatar
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(avatarColor),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = avatarInitial,

                style = TextStyle(
                    fontFamily = manrope,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
            )
        }

        // Account name and email address
        Column(
            modifier = Modifier.weight(1f),

            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = accountName,

                style = TextStyle(
                    fontFamily = manrope,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = AuthColors.HeadingText
                )
            )

            Text(
                text = email,

                style = TextStyle(
                    fontFamily = hankenGrotesk,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = AuthColors.FooterText
                )
            )
        }

        // Account selection indicator
        Text(
            text = "›",

            style = TextStyle(
                fontFamily = hankenGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp,
                color = AuthColors.FooterText
            )
        )
    }
}