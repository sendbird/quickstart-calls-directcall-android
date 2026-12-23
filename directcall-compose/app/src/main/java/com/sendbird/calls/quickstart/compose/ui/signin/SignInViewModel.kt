package com.sendbird.calls.quickstart.compose.ui.signin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sendbird.calls.quickstart.compose.calls.SignIn
import com.sendbird.calls.quickstart.compose.data.PrefStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignInUiState(
    val appId: String = "",
    val userId: String = "",
    val accessToken: String = "",
    val isLoading: Boolean = false,
    val isSignedIn: Boolean = false,
) {
    val canSignIn: Boolean get() = appId.isNotEmpty() && userId.isNotEmpty() && !isLoading
}

/** Signs in with an application ID, a user ID and an optional access token typed in by the user. */
class SignInViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(
        // Fill in the fields with the last signed-in user.
        SignInUiState(
            appId = PrefStore.appId.orEmpty(),
            userId = PrefStore.userId.orEmpty(),
            accessToken = PrefStore.accessToken.orEmpty(),
        )
    )
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun onAppIdChange(value: String) = _uiState.update { it.copy(appId = value.trim()) }

    fun onUserIdChange(value: String) = _uiState.update { it.copy(userId = value.trim()) }

    fun onAccessTokenChange(value: String) = _uiState.update { it.copy(accessToken = value.trim()) }

    fun signIn() {
        val state = _uiState.value
        if (!state.canSignIn) return
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val isSignedIn = SignIn.signIn(
                context = getApplication(),
                appId = state.appId,
                userId = state.userId,
                accessToken = state.accessToken.ifEmpty { null },
            )
            _uiState.update { it.copy(isLoading = false, isSignedIn = isSignedIn) }
        }
    }
}
