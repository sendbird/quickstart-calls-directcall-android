package com.sendbird.calls.quickstart.compose

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import com.sendbird.calls.quickstart.compose.data.PendingSignIn
import com.sendbird.calls.quickstart.compose.ui.navigation.AppNavHost
import com.sendbird.calls.quickstart.compose.ui.theme.ColorPrimaryDark
import com.sendbird.calls.quickstart.compose.ui.theme.SendbirdCallsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // White status and navigation bar icons on the purple status bar and the black navigation bar.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        if (savedInstanceState == null) handleIntent(intent)
        setContent {
            SendbirdCallsTheme {
                SystemBars {
                    AppNavHost()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    /** Intents from call notifications and `sendbird://` sign-in links. */
    private fun handleIntent(intent: Intent) {
        // MainActivity is exported for the launcher and sign-in links, so other apps can start it too.
        // Only the private alias used by this app's notifications may show or answer a call.
        if (intent.component?.className == CALL_NOTIFICATION_ALIAS) {
            intent.getStringExtra(EXTRA_CALL_ID)?.let { callId ->
                CallsManager.requestCallScreen(callId, accept = intent.getBooleanExtra(EXTRA_ACCEPT, false))
            }
        }
        intent.data?.takeIf { it.scheme == "sendbird" }?.host?.let(PendingSignIn::set)
    }

    companion object {
        private const val EXTRA_CALL_ID = "call_id"
        private const val EXTRA_ACCEPT = "accept"

        /** The activity-alias of MainActivity in AndroidManifest.xml. It is not exported. */
        private const val CALL_NOTIFICATION_ALIAS = "com.sendbird.calls.quickstart.compose.CallNotificationAlias"

        /** Opens the call screen of [callId], answering it if [accept] is true. */
        fun callIntent(context: Context, callId: String?, accept: Boolean): Intent =
            Intent()
                .setComponent(ComponentName(context, CALL_NOTIFICATION_ALIAS))
                .putExtra(EXTRA_CALL_ID, callId)
                .putExtra(EXTRA_ACCEPT, accept)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
}

/**
 * Draws the purple status bar and the black navigation bar of directcall-kotlin
 * and lays out [content] between them, above the keyboard.
 */
@Composable
private fun SystemBars(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(ColorPrimaryDark)
        )
        Box(
            Modifier
                .weight(1f)
                .consumeWindowInsets(WindowInsets.navigationBars)
                .imePadding()
        ) {
            content()
        }
        Box(
            Modifier
                .fillMaxWidth()
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
        )
    }
}
