package com.sendbird.calls.quickstart.compose.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import com.sendbird.calls.quickstart.compose.data.PendingSignIn
import com.sendbird.calls.quickstart.compose.ui.call.CallScreen
import com.sendbird.calls.quickstart.compose.ui.home.HomeScreen
import com.sendbird.calls.quickstart.compose.ui.info.ApplicationInformationScreen
import com.sendbird.calls.quickstart.compose.ui.signin.AuthenticateScreen
import com.sendbird.calls.quickstart.compose.ui.signin.SignInManuallyScreen
import com.sendbird.calls.quickstart.compose.ui.splash.SplashScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val isSigningIn = destination == null ||
        destination.hasRoute<SplashRoute>() ||
        destination.hasRoute<AuthenticateRoute>() ||
        destination.hasRoute<SignInManuallyRoute>()

    // When the system ends the app's process in the background, the activity later comes back with its last screen
    // but without a signed-in user. Sign in again on the splash screen first, once per activity.
    var hasCheckedRestoredScreen by remember { mutableStateOf(false) }
    LaunchedEffect(destination) {
        if (hasCheckedRestoredScreen || destination == null) return@LaunchedEffect
        hasCheckedRestoredScreen = true
        if (!isSigningIn && !CallsManager.isAuthenticated.value) navController.navigateAndClearBackStack(SplashRoute)
    }

    // Show the call screen for an incoming call or a notification tap, once a user is signed in.
    // Waiting until the sign-in screens are gone keeps their navigation to Home from removing the call screen.
    val callScreenRequest by CallsManager.callScreenRequest.collectAsStateWithLifecycle()
    val isAuthenticated by CallsManager.isAuthenticated.collectAsStateWithLifecycle()
    LaunchedEffect(callScreenRequest, isAuthenticated, isSigningIn) {
        val request = callScreenRequest ?: return@LaunchedEffect
        if (!isAuthenticated || isSigningIn) return@LaunchedEffect
        navController.navigate(CallRoute(callId = request.callId)) {
            launchSingleTop = true
        }
        CallsManager.consumeCallScreenRequest(request)
    }

    // A sendbird:// sign-in link opens the splash screen, which signs in with it.
    val pendingSignIn by PendingSignIn.encodedAuthInfo.collectAsStateWithLifecycle()
    LaunchedEffect(pendingSignIn, destination) {
        if (pendingSignIn != null && destination != null && !destination.hasRoute<SplashRoute>()) {
            navController.navigateAndClearBackStack(SplashRoute)
        }
    }

    NavHost(navController = navController, startDestination = SplashRoute) {
        composable<SplashRoute> {
            SplashScreen(
                onSignedIn = { navController.navigateAndClearBackStack(HomeRoute) },
                onNotSignedIn = { navController.navigateAndClearBackStack(AuthenticateRoute) },
            )
        }
        composable<AuthenticateRoute> {
            AuthenticateScreen(
                onSignedIn = { navController.navigateAndClearBackStack(HomeRoute) },
                onSignInManually = { navController.navigate(SignInManuallyRoute) },
            )
        }
        composable<SignInManuallyRoute> {
            SignInManuallyScreen(
                onSignedIn = { navController.navigateAndClearBackStack(HomeRoute) },
                onClose = { navController.popBackStack() },
            )
        }
        composable<HomeRoute> {
            HomeScreen(
                onCall = { calleeId, isVideoCall ->
                    navController.navigate(CallRoute(calleeId = calleeId, isVideoCall = isVideoCall))
                },
                onApplicationInformation = { navController.navigate(ApplicationInformationRoute) },
                onSignedOut = { navController.navigateAndClearBackStack(AuthenticateRoute) },
            )
        }
        composable<ApplicationInformationRoute> {
            ApplicationInformationScreen(onBack = { navController.popBackStack() })
        }
        composable<CallRoute> {
            CallScreen(onFinished = { navController.popBackStack() })
        }
    }
}

/** Navigates to [route] and removes every other screen, like starting an activity and finishing the current ones. */
private fun <T : Any> NavController.navigateAndClearBackStack(route: T) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
    }
}
