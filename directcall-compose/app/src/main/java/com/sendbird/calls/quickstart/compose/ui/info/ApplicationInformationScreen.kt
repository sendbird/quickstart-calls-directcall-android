package com.sendbird.calls.quickstart.compose.ui.info

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import com.sendbird.calls.quickstart.compose.ui.common.SampleToolbar
import com.sendbird.calls.quickstart.compose.ui.theme.DividerColor
import com.sendbird.calls.quickstart.compose.ui.theme.TextPrimary
import com.sendbird.calls.quickstart.compose.ui.theme.TextSecondary

/** Shows the name and the ID of the Sendbird application. */
@Composable
fun ApplicationInformationScreen(onBack: () -> Unit) {
    ApplicationInformationContent(applicationId = CallsManager.applicationId, onBack = onBack)
}

@Composable
private fun ApplicationInformationContent(applicationId: String, onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SampleToolbar(
            title = stringResource(R.string.calls_application_information),
            navigationIcon = R.drawable.icon_arrow_left,
            navigationContentDescription = stringResource(R.string.calls_back),
            onNavigationClick = onBack,
        )
        Column(Modifier.padding(horizontal = 16.dp)) {
            InformationItem(stringResource(R.string.calls_application_name), stringResource(R.string.calls_app_name))
            InformationItem(stringResource(R.string.calls_application_id), applicationId)
        }
    }
}

@Composable
private fun InformationItem(title: String, value: String) {
    Text(title, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(top = 16.dp))
    Text(
        text = value,
        color = TextPrimary,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        modifier = Modifier.padding(top = 6.dp, bottom = 16.dp),
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DividerColor)
    )
}

@Preview
@Composable
private fun ApplicationInformationPreview() {
    ApplicationInformationContent(applicationId = "YOUR_APPLICATION_ID", onBack = {})
}
