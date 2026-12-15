


package com.example.yeddit.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AuthDivider(
    text: String,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier
            .width(354.dp)
            .height(43.dp)
            .padding(top = 20.dp),

        horizontalArrangement =
            Arrangement.spacedBy(26.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        // Left divider line
        HorizontalDivider(
            modifier = Modifier.weight(1f),

            thickness = 1.dp,

            color = AuthColors.DividerLine
        )

        // Alternative authentication text
        Text(
            text = text,

            style = AuthTypography.DividerText,

            color = AuthColors.DividerText,

            maxLines = 1,

            softWrap = false
        )

        // Right divider line
        HorizontalDivider(
            modifier = Modifier.weight(1f),

            thickness = 1.dp,

            color = AuthColors.DividerLine
        )
    }
}
