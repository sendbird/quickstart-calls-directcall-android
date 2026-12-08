package com.sendbird.calls.quickstart.compose.ui.dial

import androidx.lifecycle.ViewModel
import com.sendbird.calls.quickstart.compose.data.PrefStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DialUiState(
    val calleeId: String = "",
) {
    val canCall: Boolean get() = calleeId.isNotBlank()
}

class DialViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(
        DialUiState(calleeId = PrefStore.calleeId.orEmpty())
    )
    val uiState: StateFlow<DialUiState> = _uiState.asStateFlow()

    fun onCalleeIdChange(value: String) = _uiState.update { it.copy(calleeId = value.trim()) }

    /** Remembers the callee so that the field is filled in next time. */
    fun onCall() {
        PrefStore.calleeId = _uiState.value.calleeId
    }
}
