package com.sendbird.calls.quickstart.compose.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import com.sendbird.calls.quickstart.compose.data.PrefStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val userId: String = "",
    val nickname: String? = null,
    val profileUrl: String? = null,
    val isSigningOut: Boolean = false,
    val isSignedOut: Boolean = false,
)

class SettingsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(
        SettingsUiState(
            userId = CallsManager.currentUser?.userId.orEmpty(),
            nickname = CallsManager.currentUser?.nickname,
            profileUrl = CallsManager.currentUser?.profileUrl,
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun signOut() {
        if (_uiState.value.isSigningOut) return
        _uiState.update { it.copy(isSigningOut = true) }
        viewModelScope.launch {
            CallsManager.deauthenticate()
            PrefStore.clearUser()
            _uiState.update { it.copy(isSigningOut = false, isSignedOut = true) }
        }
    }
}
