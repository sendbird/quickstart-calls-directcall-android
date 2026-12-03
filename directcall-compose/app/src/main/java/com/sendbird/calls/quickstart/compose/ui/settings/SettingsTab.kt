package com.sendbird.calls.quickstart.compose.ui.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.ui.common.ProfileImage
import com.sendbird.calls.quickstart.compose.ui.theme.DividerColor
import com.sendbird.calls.quickstart.compose.ui.theme.TextHint
import com.sendbird.calls.quickstart.compose.ui.theme.TextPrimary
import com.sendbird.calls.quickstart.compose.ui.theme.TextSecondary

@Composable
fun SettingsTab(
    onApplicationInformation: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: SettingsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isSignedOut) {
        if (uiState.isSignedOut) onSignedOut()
    }
    SettingsContent(
        uiState = uiState,
        onApplicationInformation = onApplicationInformation,
        onSignOut = viewModel::signOut,
    )
}

@Composable
private fun SettingsContent(
    uiState: SettingsUiState,
    onApplicationInformation: () -> Unit,
    onSignOut: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(20.dp))
        ProfileImage(uiState.profileUrl, Modifier.size(64.dp))
        Text(
            text = uiState.nickname?.takeIf { it.isNotEmpty() } ?: stringResource(R.string.calls_empty_nickname),
            color = TextPrimary,
            fontSize = 16.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.01).em,
            lineHeight = 24.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Row {
            Text(stringResource(R.string.calls_user_id), color = TextHint, fontSize = 12.sp)
            Spacer(Modifier.width(4.dp))
            Text(uiState.userId, color = TextSecondary, fontSize = 12.sp)
        }

        HorizontalLine(Modifier.padding(top = 19.dp))
        SettingsItem(R.drawable.info, stringResource(R.string.calls_application_information), onApplicationInformation) {
            Image(painterResource(R.drawable.icon_shevron_right), contentDescription = null)
        }
        HorizontalLine()
        SettingsItem(R.drawable.leave, stringResource(R.string.calls_sign_out), onSignOut, enabled = !uiState.isSigningOut)
        HorizontalLine()
    }
}

@Composable
private fun SettingsItem(
    @DrawableRes icon: Int,
    title: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp)
            .clickable(enabled = enabled, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(icon), contentDescription = null)
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 16.sp,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp, end = 30.dp),
        )
        trailing()
    }
}

@Composable
private fun HorizontalLine(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DividerColor)
    )
}

@Preview
@Composable
private fun SettingsPreview() {
    SettingsContent(
        uiState = SettingsUiState(userId = "alice", nickname = "Alice"),
        onApplicationInformation = {},
        onSignOut = {},
    )
}
