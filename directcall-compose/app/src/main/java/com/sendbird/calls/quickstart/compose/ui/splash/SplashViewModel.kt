package com.sendbird.calls.quickstart.compose.ui.splash

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import com.sendbird.calls.quickstart.compose.calls.SignIn
import com.sendbird.calls.quickstart.compose.data.PendingSignIn
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** How long the logo is shown at least. */
private const val SPLASH_TIME_MS = 1_000L

class SplashViewModel(application: Application) : AndroidViewModel(application) {
    /** `null` while signing in, then whether a user is signed in. */
    private val _isSignedIn = MutableStateFlow<Boolean?>(null)
    val isSignedIn: StateFlow<Boolean?> = _isSignedIn.asStateFlow()

    init {
        viewModelScope.launch {
            val minimumTime = async { delay(SPLASH_TIME_MS) }
            val link = PendingSignIn.consume()
            val isSignedIn = if (link != null) signInWithLink(link) else autoSignIn()
            minimumTime.await()
            _isSignedIn.value = isSignedIn
        }
    }

    /**
     * Signs in again with the saved user. If that fails while a call delivered by push is waiting, e.g. without
     * a network connection, the call cannot be answered: end it and tell the user, instead of letting it ring.
     */
    private suspend fun autoSignIn(): Boolean {
        val context = getApplication<Application>()
        val isSignedIn = SignIn.autoSignIn(context)
        if (!isSignedIn && CallsManager.endCallWaitingForSignIn()) {
            Toast.makeText(context, R.string.calls_auto_sign_in_failed_call_ended, Toast.LENGTH_LONG).show()
        }
        return isSignedIn
    }

    /** Signs in with a `sendbird://` link, which has the same sign-in information as the QR code. */
    private suspend fun signInWithLink(link: String): Boolean {
        val context = getApplication<Application>()
        val result = SignIn.signInWithEncodedAuthInfo(context, link)
        when (result) {
            null -> Toast.makeText(context, R.string.calls_invalid_deep_link, Toast.LENGTH_SHORT).show()
            false -> Toast.makeText(context, R.string.calls_deep_linking_to_authenticate_failed, Toast.LENGTH_SHORT).show()
            true -> Unit
        }
        return result == true
    }
}
