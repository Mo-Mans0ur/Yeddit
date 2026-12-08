
package com.example.yeddit.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class AuthLanguage {
    TR,
    EN
}

@Composable
fun AuthLanguageSelector(
    selectedLanguage: AuthLanguage,
    onLanguageSelected: (AuthLanguage) -> Unit,
    modifier: Modifier = Modifier
) {

    val containerShape = RoundedCornerShape(22.dp)
    val optionShape = RoundedCornerShape(18.dp)

    // Animates the position of the burgundy selection pill
    val indicatorOffset by animateDpAsState(

        targetValue = if (
            selectedLanguage == AuthLanguage.TR
        ) {
            4.dp
        } else {
            80.dp
        },

        animationSpec = tween(
            durationMillis = 300,
            easing = LinearOutSlowInEasing
        ),

        label = "LanguageIndicator"
    )

    Box(
        modifier = modifier
            .size(
                width = 156.dp,
                height = 44.dp
            )
            .clip(containerShape)
            .background(AuthColors.LanguageBackground)
            .border(
                width = 1.dp,
                color = AuthColors.LanguageBorder,
                shape = containerShape
            )
            .selectableGroup()
    ) {

        // Animated burgundy background
        Box(
            modifier = Modifier
                .offset(
                    x = indicatorOffset,
                    y = 4.dp
                )
                .size(
                    width = 72.dp,
                    height = 36.dp
                )
                .background(
                    color = AuthColors.LanguageSelected,
                    shape = optionShape
                )
        )

        // Turkish language option
        LanguageOption(
            language = AuthLanguage.TR,

            selected =
                selectedLanguage == AuthLanguage.TR,

            onClick = {
                onLanguageSelected(AuthLanguage.TR)
            },

            modifier = Modifier.offset(
                x = 4.dp,
                y = 4.dp
            )
        )

        // English language option
        LanguageOption(
            language = AuthLanguage.EN,

            selected =
                selectedLanguage == AuthLanguage.EN,

            onClick = {
                onLanguageSelected(AuthLanguage.EN)
            },

            modifier = Modifier.offset(
                x = 80.dp,
                y = 4.dp
            )
        )
    }
}

@Composable
private fun LanguageOption(
    language: AuthLanguage,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    // Smoothly changes the label color
    val textColor by animateColorAsState(

        targetValue = if (selected) {
            AuthColors.LanguageSelectedText
        } else {
            AuthColors.LanguageUnselectedText
        },

        animationSpec = tween(
            durationMillis = 300,
            easing = LinearOutSlowInEasing
        ),

        label = "LanguageTextColor"
    )

    Box(
        modifier = modifier
            .size(
                width = 72.dp,
                height = 36.dp
            )
            .clip(RoundedCornerShape(18.dp))
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            )
    ) {

        // Flag positioning
        Box(
            modifier = Modifier.offset(
                x = 10.dp,
                y = 10.dp
            )
        ) {

            when (language) {

                AuthLanguage.TR -> TurkishFlag()

                AuthLanguage.EN -> EnglandFlag()
            }
        }

        // Language label positioning
        Box(
            modifier = Modifier
                .offset(
                    x = 41.dp,
                    y = 10.dp
                )
                .size(
                    width = 16.dp,
                    height = 16.dp
                ),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = language.name,

                style = AuthTypography.LanguageLabel,

                color = textColor,

                maxLines = 1,

                softWrap = false
            )
        }
    }
}

@Composable
private fun TurkishFlag() {

    val flagRed = Color(0xFFE30A17)

    Canvas(
        modifier = Modifier
            .size(
                width = 24.dp,
                height = 16.dp
            )
            .clip(RoundedCornerShape(3.dp))
    ) {

        val width = size.width
        val height = size.height

        // Red background
        drawRect(
            color = flagRed
        )

        // White outer crescent
        drawCircle(
            color = Color.White,

            radius = height * 0.25f,

            center = Offset(
                x = width * 0.3333f,
                y = height * 0.5f
            )
        )

        // Red inner crescent
        drawCircle(
            color = flagRed,

            radius = height * 0.2f,

            center = Offset(
                x = width * 0.375f,
                y = height * 0.5f
            )
        )

        // Five-pointed star
        val star = Path()

        val centerX = width * 0.61f
        val centerY = height * 0.5f

        val outerRadius = height * 0.155f
        val innerRadius = outerRadius * 0.382f

        for (index in 0 until 10) {

            val angle =
                index * PI / 5.0 - PI / 2.0

            val radius = if (index % 2 == 0) {
                outerRadius
            } else {
                innerRadius
            }

            val x = centerX +
                    cos(angle).toFloat() * radius

            val y = centerY +
                    sin(angle).toFloat() * radius

            if (index == 0) {

                star.moveTo(x, y)

            } else {

                star.lineTo(x, y)
            }
        }

        star.close()

        drawPath(
            path = star,
            color = Color.White
        )
    }
}

@Composable
private fun EnglandFlag() {

    val crossColor = Color(0xFFCE1126)

    Canvas(
        modifier = Modifier
            .size(
                width = 24.dp,
                height = 16.dp
            )
            .clip(RoundedCornerShape(3.dp))
    ) {

        val width = size.width
        val height = size.height

        val crossThickness = height * 0.2f

        // White background
        drawRect(
            color = Color.White
        )

        // Horizontal red cross
        drawLine(
            color = crossColor,

            start = Offset(
                x = 0f,
                y = height / 2f
            ),

            end = Offset(
                x = width,
                y = height / 2f
            ),

            strokeWidth = crossThickness
        )

        // Vertical red cross
        drawLine(
            color = crossColor,

            start = Offset(
                x = width / 2f,
                y = 0f
            ),

            end = Offset(
                x = width / 2f,
                y = height
            ),

            strokeWidth = crossThickness
        )
    }
}
