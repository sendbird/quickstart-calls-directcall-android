package com.sendbird.calls.quickstart.compose.ui.signin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.ui.common.FilledButton
import com.sendbird.calls.quickstart.compose.ui.common.OutlinedButton
import com.sendbird.calls.quickstart.compose.ui.theme.DividerColor
import com.sendbird.calls.quickstart.compose.ui.theme.TextPrimary
import com.sendbird.calls.quickstart.compose.ui.theme.TextSecondary

/** Lets the user sign in with the QR code from Sendbird Dashboard or with an ID. */
@Composable
fun AuthenticateScreen(
    onSignedIn: () -> Unit,
    onSignInManually: () -> Unit,
    viewModel: AuthenticateViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isSignedIn) {
        if (uiState.isSignedIn) onSignedIn()
    }

    // Scans the sign-in QR code shown in the Calls studio on Sendbird Dashboard.
    val qrPrompt = stringResource(R.string.calls_scanning_a_qrcode_description)
    val qrScanner = rememberLauncherForActivityResult(ScanContract()) { result ->
        viewModel.onQrCodeScanned(result.contents)
    }

    AuthenticateContent(
        isBusy = uiState.isBusy,
        appVersion = viewModel.appVersion,
        sdkVersion = viewModel.sdkVersion,
        onSignInWithQrCode = {
            viewModel.onScanQrCodeStarted()
            qrScanner.launch(
                ScanOptions()
                    .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    .setPrompt(qrPrompt)
                    .setBeepEnabled(false)
                    .setOrientationLocked(false)
            )
        },
        onSignInManually = onSignInManually,
    )
}

@Composable
private fun AuthenticateContent(
    isBusy: Boolean,
    appVersion: String,
    sdkVersion: String,
    onSignInWithQrCode: () -> Unit,
    onSignInManually: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier.padding(start = 24.dp, top = 56.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.ic_logo_symbol), contentDescription = null)
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.calls_app_name),
                color = TextPrimary,
                fontSize = 24.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(40.dp))
            FilledButton(
                text = stringResource(R.string.calls_sign_in_with_qrcode),
                onClick = onSignInWithQrCode,
                enabled = !isBusy,
            )
            OrDivider(Modifier.padding(vertical = 24.dp))
            OutlinedButton(
                text = stringResource(R.string.calls_sign_in_manually),
                onClick = onSignInManually,
                enabled = !isBusy,
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        ) {
            Text(stringResource(R.string.calls_quickstart_version, appVersion), color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.width(16.dp))
            Text(stringResource(R.string.calls_sdk_version, sdkVersion), color = TextSecondary, fontSize = 12.sp)
        }
    }
}

/** A line with "Or" in the middle. */
@Composable
private fun OrDivider(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(DividerColor)
        )
        Text(
            text = stringResource(R.string.calls_or),
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(DividerColor)
        )
    }
}

@Preview
@Composable
private fun AuthenticatePreview() {
    AuthenticateContent(
        isBusy = false,
        appVersion = "1.0.0",
        sdkVersion = "1.12.5",
        onSignInWithQrCode = {},
        onSignInManually = {},
    )
}
