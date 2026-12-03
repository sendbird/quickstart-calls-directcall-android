package com.sendbird.calls.quickstart.compose.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** A `sendbird://` sign-in link that was opened and is waiting for the sign-in screen. */
object PendingSignIn {
    private val _encodedAuthInfo = MutableStateFlow<String?>(null)
    val encodedAuthInfo: StateFlow<String?> = _encodedAuthInfo.asStateFlow()

    fun set(encoded: String) {
        _encodedAuthInfo.value = encoded
    }

    /** Returns the pending link and clears it. */
    fun consume(): String? = _encodedAuthInfo.value.also { _encodedAuthInfo.value = null }
}
