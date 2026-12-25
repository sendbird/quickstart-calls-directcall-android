package com.sendbird.calls.quickstart.compose.ui.signin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.ui.common.FilledButton
import com.sendbird.calls.quickstart.compose.ui.common.SampleTextField
import com.sendbird.calls.quickstart.compose.ui.common.SampleToolbar

/** Signs in with an application ID, a user ID and an optional access token. */
@Composable
fun SignInManuallyScreen(
    onSignedIn: () -> Unit,
    onClose: () -> Unit,
    viewModel: SignInViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isSignedIn) {
        if (uiState.isSignedIn) onSignedIn()
    }
    SignInManuallyContent(
        uiState = uiState,
        onAppIdChange = viewModel::onAppIdChange,
        onUserIdChange = viewModel::onUserIdChange,
        onAccessTokenChange = viewModel::onAccessTokenChange,
        onSignIn = viewModel::signIn,
        onClose = onClose,
    )
}

@Composable
private fun SignInManuallyContent(
    uiState: SignInUiState,
    onAppIdChange: (String) -> Unit,
    onUserIdChange: (String) -> Unit,
    onAccessTokenChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SampleToolbar(
            title = stringResource(R.string.calls_sign_in_manually_title),
            navigationIcon = R.drawable.icon_close,
            navigationContentDescription = stringResource(R.string.calls_close),
            onNavigationClick = onClose,
        )
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
        ) {
            val isEnabled = !uiState.isLoading
            Spacer(Modifier.height(24.dp))
            SampleTextField(uiState.appId, onAppIdChange, stringResource(R.string.calls_app_id), enabled = isEnabled)
            Spacer(Modifier.height(24.dp))
            SampleTextField(uiState.userId, onUserIdChange, stringResource(R.string.calls_user_id), enabled = isEnabled)
            Spacer(Modifier.height(24.dp))
            SampleTextField(
                uiState.accessToken,
                onAccessTokenChange,
                stringResource(R.string.calls_access_token),
                enabled = isEnabled,
                isPassword = true,
            )
            Spacer(Modifier.height(32.dp))
            FilledButton(
                text = stringResource(R.string.calls_sign_in),
                onClick = onSignIn,
                enabled = uiState.canSignIn,
            )
        }
    }
}

@Preview
@Composable
private fun SignInManuallyPreview() {
    SignInManuallyContent(
        uiState = SignInUiState(appId = "YOUR_APP_ID", userId = "alice"),
        onAppIdChange = {},
        onUserIdChange = {},
        onAccessTokenChange = {},
        onSignIn = {},
        onClose = {},
    )
}
