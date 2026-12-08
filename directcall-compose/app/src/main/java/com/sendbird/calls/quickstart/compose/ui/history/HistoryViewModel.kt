package com.sendbird.calls.quickstart.compose.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sendbird.calls.DirectCallLog
import com.sendbird.calls.quickstart.compose.calls.CallHistory
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val callLogs: List<DirectCallLog> = emptyList(),
    val isLoading: Boolean = false,
    /** A page has been loaded. Until then the empty history is not shown. */
    val isLoaded: Boolean = false,
    val hasMore: Boolean = true,
    val errorMessage: String? = null,
)

class HistoryViewModel : ViewModel() {
    private val history = CallHistory()

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadMore()
        // Add calls that end while the history is open.
        viewModelScope.launch {
            CallsManager.endedCallLogs.collect { callLog ->
                _uiState.update { state ->
                    if (state.callLogs.any { it.callId == callLog.callId }) state
                    else state.copy(callLogs = listOf(callLog) + state.callLogs)
                }
            }
        }
    }

    /** Loads the next page. Called when the list is scrolled to the end. */
    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || !state.hasMore) return
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val page = history.next()
                _uiState.update { current ->
                    val known = current.callLogs.mapTo(HashSet()) { it.callId }
                    current.copy(
                        callLogs = current.callLogs + page.filter { it.callId !in known },
                        isLoading = false,
                        isLoaded = true,
                        hasMore = history.hasNext,
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message.orEmpty()) }
            }
        }
    }

    fun onErrorShown() = _uiState.update { it.copy(errorMessage = null) }
}
