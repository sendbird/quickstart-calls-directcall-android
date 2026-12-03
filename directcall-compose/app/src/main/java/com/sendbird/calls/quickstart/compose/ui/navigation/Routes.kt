package com.sendbird.calls.quickstart.compose.ui.navigation

import kotlinx.serialization.Serializable

/** Shows the logo while signing in again with the saved user or a `sendbird://` sign-in link. */
@Serializable
data object SplashRoute

/** Lets the user choose how to sign in: with a QR code or with an ID. */
@Serializable
data object AuthenticateRoute

/** Signs in with an application ID, a user ID and an access token typed in by the user. */
@Serializable
data object SignInManuallyRoute

/** The main screen with the Dial, Recents and Settings tabs. */
@Serializable
data object HomeRoute

@Serializable
data object ApplicationInformationRoute

/**
 * The call screen. Either [calleeId] (an outgoing call to make) or [callId] (an existing call to show) is set.
 * Accept in the notification is passed through `CallsManager.acceptRequest`, which also reaches a call screen
 * that is already open.
 */
@Serializable
data class CallRoute(
    val calleeId: String? = null,
    val isVideoCall: Boolean = false,
    val callId: String? = null,
)
