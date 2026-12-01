package com.sendbird.calls.quickstart.compose.ui.signin

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import com.sendbird.calls.quickstart.compose.calls.SignIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthenticateUiState(
    /** The buttons are disabled while the QR code is scanned and the user is signed in with it. */
    val isBusy: Boolean = false,
    val isSignedIn: Boolean = false,
)

class AuthenticateViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(AuthenticateUiState())
    val uiState: StateFlow<AuthenticateUiState> = _uiState.asStateFlow()

    val sdkVersion: String = CallsManager.sdkVersion

    val appVersion: String = application.packageManager
        .getPackageInfo(application.packageName, 0).versionName.orEmpty()

    fun onScanQrCodeStarted() = _uiState.update { it.copy(isBusy = true) }

    /** Signs in with the QR code of the Calls studio on Sendbird Dashboard. [contents] is `null` if scanning was canceled. */
    fun onQrCodeScanned(contents: String?) {
        if (contents == null) {
            _uiState.update { it.copy(isBusy = false) }
            return
        }
        val context = getApplication<Application>()
        viewModelScope.launch {
            when (SignIn.signInWithEncodedAuthInfo(context, contents)) {
                true -> _uiState.update { it.copy(isSignedIn = true) }
                false -> _uiState.update { it.copy(isBusy = false) }
                null -> {
                    Toast.makeText(context, R.string.calls_invalid_qrcode, Toast.LENGTH_SHORT).show()
                    _uiState.update { it.copy(isBusy = false) }
                }
            }
        }
    }
}
