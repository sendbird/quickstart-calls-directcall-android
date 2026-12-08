package com.sendbird.calls.quickstart.compose.ui.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.sendbird.calls.User
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import com.sendbird.calls.quickstart.compose.ui.common.ProfileImage
import com.sendbird.calls.quickstart.compose.ui.common.RequestPermissionsOnce
import com.sendbird.calls.quickstart.compose.ui.common.SampleToolbar
import com.sendbird.calls.quickstart.compose.ui.common.rememberCallStarter
import com.sendbird.calls.quickstart.compose.ui.dial.DialTab
import com.sendbird.calls.quickstart.compose.ui.history.HistoryTab
import com.sendbird.calls.quickstart.compose.ui.settings.SettingsTab
import com.sendbird.calls.quickstart.compose.ui.theme.DividerColor
import com.sendbird.calls.quickstart.compose.ui.theme.TextPrimary
import com.sendbird.calls.quickstart.compose.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/** The tabs at the bottom of the main screen. Each has a filled icon for when it is selected. */
private enum class HomeTab(
    @StringRes val title: Int?,
    @DrawableRes val icon: Int,
    @DrawableRes val selectedIcon: Int,
) {
    DIAL(null, R.drawable.ic_call, R.drawable.ic_call_filled),
    HISTORY(R.string.calls_history, R.drawable.ic_layout_default, R.drawable.icon_call_history),
    SETTINGS(R.string.calls_settings, R.drawable.ic_settings, R.drawable.icon_settings_filled),
}

@Composable
fun HomeScreen(
    onCall: (calleeId: String, isVideoCall: Boolean) -> Unit,
    onApplicationInformation: () -> Unit,
    onSignedOut: () -> Unit,
) {
    val pagerState = rememberPagerState { HomeTab.entries.size }
    val scope = rememberCoroutineScope()
    val startCall = rememberCallStarter(onCall)
    RequestPermissionsOnce()

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        val currentTab = HomeTab.entries[pagerState.currentPage]
        SampleToolbar(title = currentTab.title?.let { stringResource(it) }) {
            // The Dial tab shows the signed-in user instead of a title.
            if (currentTab == HomeTab.DIAL) CurrentUser(CallsManager.currentUser)
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            beyondViewportPageCount = HomeTab.entries.size - 1, // Keep every tab loaded, like a ViewPager with fragments.
        ) { page ->
            when (HomeTab.entries[page]) {
                HomeTab.DIAL -> DialTab(onCall = startCall)
                HomeTab.HISTORY -> HistoryTab(onCall = startCall)
                HomeTab.SETTINGS -> SettingsTab(
                    onApplicationInformation = onApplicationInformation,
                    onSignedOut = onSignedOut,
                )
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(DividerColor)
        )
        Row(Modifier.padding(horizontal = 24.dp)) {
            HomeTab.entries.forEachIndexed { index, tab ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { scope.launch { pagerState.scrollToPage(index) } },
                    contentAlignment = Alignment.Center,
                ) {
                    val isSelected = index == pagerState.currentPage
                    Image(
                        painter = painterResource(if (isSelected) tab.selectedIcon else tab.icon),
                        contentDescription = tab.title?.let { stringResource(it) },
                    )
                }
            }
        }
    }
}

/** The signed-in user's profile image, nickname and user ID in the toolbar. */
@Composable
private fun CurrentUser(user: User?) {
    Row(
        modifier = Modifier.padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileImage(user?.profileUrl, Modifier.size(34.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = user?.nickname?.takeIf { it.isNotEmpty() } ?: stringResource(R.string.calls_empty_nickname),
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.01).em,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.calls_user_id_format, user?.userId.orEmpty()),
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
