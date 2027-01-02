
package com.example.yeddit.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

@Composable
fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val buttonShape = RoundedCornerShape(33.dp)

    Surface(
        onClick = onClick,

        enabled = enabled,

        modifier = modifier
            .width(334.dp)
            .height(53.87.dp),

        shape = buttonShape,

        color = if (enabled) {
            AuthColors.Primary
        } else {
            AuthColors.Primary.copy(alpha = 0.5f)
        },

        contentColor = AuthColors.OnPrimary,

        tonalElevation = 0.dp,

        shadowElevation = 0.dp
    ) {

        Box(
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = text,

                style = AuthTypography.ButtonText,

                color = AuthColors.OnPrimary
            )
        }
    }
}

@Composable
fun AuthSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    val buttonShape = RoundedCornerShape(33.dp)

    Surface(
        onClick = onClick,

        enabled = enabled,

        modifier = modifier
            .width(334.dp)
            .height(53.87.dp)
            .dropShadow(
                shape = buttonShape,
                shadow = Shadow(
                    radius = 8.dp,
                    spread = 0.dp,
                    color = AuthColors.ButtonShadow,
                    offset = DpOffset(
                        x = 0.dp,
                        y = 4.dp
                    )
                )
            ),

        shape = buttonShape,

        color = AuthColors.Surface,

        contentColor = AuthColors.PrimaryText,

        tonalElevation = 0.dp,

        shadowElevation = 0.dp
    ) {

        Box(
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = text,

                style = AuthTypography.ButtonText,

                color = if (enabled) {
                    AuthColors.PrimaryText
                } else {
                    AuthColors.PrimaryText.copy(alpha = 0.5f)
                }
            )
        }
    }
}
