package com.sendbird.calls.quickstart.compose.data

import android.util.Base64
import org.json.JSONObject

/**
 * Sign-in information encoded in the QR code of the Calls studio on Sendbird Dashboard,
 * and in `sendbird://<encoded>` links: Base64 of `{"app_id": ..., "user_id": ..., "access_token": ...}`.
 */
data class EncodedAuthInfo(
    val appId: String,
    val userId: String,
    val accessToken: String?,
) {
    companion object {
        /** Returns `null` if [encoded] is not valid sign-in information. */
        fun decode(encoded: String?): EncodedAuthInfo? = runCatching {
            val json = JSONObject(String(Base64.decode(encoded, Base64.DEFAULT)))
            EncodedAuthInfo(
                appId = json.getString("app_id"),
                userId = json.getString("user_id"),
                accessToken = json.optString("access_token").ifBlank { null },
            ).takeIf { it.appId.isNotBlank() && it.userId.isNotBlank() }
        }.getOrNull()
    }
}
