package com.sendbird.calls.quickstart.compose.ui.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.quickstart.compose.R

/** Shows the logo while signing in again with the saved user. */
@Composable
fun SplashScreen(
    onSignedIn: () -> Unit,
    onNotSignedIn: () -> Unit,
    viewModel: SplashViewModel = viewModel(),
) {
    val isSignedIn by viewModel.isSignedIn.collectAsStateWithLifecycle()
    LaunchedEffect(isSignedIn) {
        when (isSignedIn) {
            true -> onSignedIn()
            false -> onNotSignedIn()
            null -> Unit
        }
    }
    SplashContent()
}

@Composable
private fun SplashContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(R.drawable.ic_logo_horizontal), contentDescription = null)
    }
}

@Preview
@Composable
private fun SplashPreview() {
    SplashContent()
}
