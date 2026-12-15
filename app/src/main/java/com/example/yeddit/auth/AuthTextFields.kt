
package com.example.yeddit.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation =
        VisualTransformation.None,
    trailingContent: (@Composable () -> Unit)? = null
) {

    var isFocused by remember {
        mutableStateOf(false)
    }

    val fieldShape = RoundedCornerShape(9.dp)

    val borderColor = when {

        isError -> AuthColors.ErrorText

        isFocused -> AuthColors.InputFocused

        else -> Color.Transparent
    }

    Column(
        modifier = modifier.width(354.dp)
    ) {

        // Label above the input field
        Text(
            text = label,
            style = AuthTypography.FieldLabel,
            color = AuthColors.FieldLabel
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Custom input field
        BasicTextField(
            value = value,

            onValueChange = onValueChange,

            enabled = enabled,

            singleLine = true,

            textStyle = AuthTypography.InputText.copy(
                color = AuthColors.InputText
            ),

            cursorBrush = SolidColor(
                AuthColors.InputCursor
            ),

            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),

            keyboardActions = keyboardActions,

            visualTransformation = visualTransformation,

            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .onFocusChanged { focusState ->

                    isFocused = focusState.isFocused
                }
                .semantics {
                    contentDescription = label
                },

            decorationBox = { innerTextField ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(
                            color = if (enabled) {
                                AuthColors.InputBackground
                            } else {
                                AuthColors.InputDisabled
                            },

                            shape = fieldShape
                        )
                        .border(
                            width = 1.dp,
                            color = borderColor,
                            shape = fieldShape
                        )
                        .padding(horizontal = 12.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier.weight(1f),

                        contentAlignment =
                            Alignment.CenterStart
                    ) {

                        innerTextField()
                    }

                    if (trailingContent != null) {

                        Spacer(
                            modifier = Modifier.width(8.dp)
                        )

                        trailingContent()
                    }
                }
            }
        )

        // Validation error below the input
        if (isError && !errorMessage.isNullOrBlank()) {

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = errorMessage,

                style = AuthTypography.FooterText,

                color = AuthColors.ErrorText
            )
        }
    }
}

@Composable
fun AuthEmailField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {

    AuthTextField(
        value = value,

        onValueChange = onValueChange,

        label = label,

        modifier = modifier,

        enabled = enabled,

        isError = isError,

        errorMessage = errorMessage,

        keyboardType = KeyboardType.Email,

        imeAction = imeAction,

        keyboardActions = keyboardActions
    )
}

@Composable
fun AuthPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    passwordVisible: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    showPasswordText: String = "Show",
    hidePasswordText: String = "Hide"
) {

    AuthTextField(
        value = value,

        onValueChange = onValueChange,

        label = label,

        modifier = modifier,

        enabled = enabled,

        isError = isError,

        errorMessage = errorMessage,

        keyboardType = KeyboardType.Password,

        imeAction = imeAction,

        keyboardActions = keyboardActions,

        visualTransformation = if (passwordVisible) {

            VisualTransformation.None

        } else {

            PasswordVisualTransformation()
        },

        trailingContent = {

            // Only display visibility control when typing
            if (value.isNotEmpty()) {

                Text(
                    text = if (passwordVisible) {
                        hidePasswordText
                    } else {
                        showPasswordText
                    },

                    style = AuthTypography.LinkText,

                    color = AuthColors.LinkText,

                    modifier = Modifier
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            onClick =
                                onTogglePasswordVisibility
                        )
                        .padding(
                            horizontal = 4.dp,
                            vertical = 12.dp
                        )
                )
            }
        }
    )
}
