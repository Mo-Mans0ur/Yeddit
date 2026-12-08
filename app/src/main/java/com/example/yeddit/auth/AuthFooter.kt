
package com.example.yeddit.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

@Composable
fun AuthFooter(
    supportingText: String,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    Box(
        modifier = modifier
            .width(334.dp)
            .heightIn(min = 16.dp)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onActionClick
            ),

        contentAlignment = Alignment.Center
    ) {

        Text(
            text = buildAnnotatedString {

                // Supporting text: Manrope Medium
                withStyle(
                    style = SpanStyle(
                        color = AuthColors.FooterText,
                        fontWeight = FontWeight.Medium
                    )
                ) {

                    append(supportingText)
                }

                append(" ")

                // Action text: Manrope Bold
                withStyle(
                    style = SpanStyle(
                        color = AuthColors.LinkText,
                        fontWeight = FontWeight.Bold
                    )
                ) {

                    append(actionText)
                }
            },

            style = AuthTypography.FooterText
        )
    }
}
