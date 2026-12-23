package com.sendbird.calls.quickstart.compose.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.ui.theme.ButtonPurple
import com.sendbird.calls.quickstart.compose.ui.theme.ButtonPurpleLight
import com.sendbird.calls.quickstart.compose.ui.theme.ButtonPurplePressed
import com.sendbird.calls.quickstart.compose.ui.theme.ColorPrimary
import com.sendbird.calls.quickstart.compose.ui.theme.DisabledBackground
import com.sendbird.calls.quickstart.compose.ui.theme.DividerColor
import com.sendbird.calls.quickstart.compose.ui.theme.TextHint

/**
 * An image that works as a button and changes its image with its state,
 * like an `ImageView` with a selector drawable in directcall-kotlin.
 */
@Composable
fun StateImageButton(
    @DrawableRes image: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes pressedImage: Int? = null,
    @DrawableRes selectedImage: Int? = null,
    @DrawableRes disabledImage: Int? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val current = when {
        !enabled && disabledImage != null -> disabledImage
        selected && selectedImage != null -> selectedImage
        isPressed && pressedImage != null -> pressedImage
        else -> image
    }
    Image(
        painter = painterResource(current),
        contentDescription = contentDescription,
        modifier = modifier
            .semantics { this.selected = selected }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
    )
}

/** A user's profile image in a circle, or [placeholder] when the user has none. */
@Composable
fun ProfileImage(
    profileUrl: String?,
    modifier: Modifier = Modifier,
    @DrawableRes placeholder: Int = R.drawable.icon_avatar,
) {
    Box(modifier) {
        Image(painterResource(placeholder), contentDescription = null, modifier = Modifier.matchParentSize())
        if (!profileUrl.isNullOrEmpty()) {
            AsyncImage(
                model = profileUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape),
            )
        }
    }
}

/** The purple button of the sign-in screens, e.g. "Sign in with QR code". */
@Composable
fun FilledButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    SampleButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        background = { isPressed -> if (isPressed) ButtonPurplePressed else ButtonPurple },
        border = null,
        textColor = Color(0xE1FFFFFF),
    )
}

/** The white button with a purple border, e.g. "Sign in with ID". */
@Composable
fun OutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    SampleButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        background = { isPressed -> if (isPressed) ButtonPurpleLight else Color.White },
        border = BorderStroke(1.dp, ButtonPurple),
        textColor = ButtonPurple,
    )
}

@Composable
private fun SampleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    background: (isPressed: Boolean) -> Color,
    border: BorderStroke?,
    textColor: Color,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(if (enabled) background(isPressed) else DisabledBackground)
            .then(if (enabled && border != null) Modifier.border(border, shape) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) textColor else DividerColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.03.em,
        )
    }
}

/** The gray text field of the sign-in and dial screens (a filled `TextInputLayout` in directcall-kotlin). */
@Composable
fun SampleTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPassword: Boolean = false,
) {
    val focusManager = LocalFocusManager.current
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        enabled = enabled,
        textStyle = TextStyle(fontSize = 16.sp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = DisabledBackground,
            unfocusedContainerColor = DisabledBackground,
            disabledContainerColor = DisabledBackground,
            focusedLabelColor = TextHint,
            unfocusedLabelColor = TextHint,
            disabledLabelColor = TextHint,
            focusedIndicatorColor = ColorPrimary,
            unfocusedIndicatorColor = Color(0x6B000000),
            cursorColor = ColorPrimary,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}
