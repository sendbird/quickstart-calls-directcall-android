package com.sendbird.calls.quickstart.compose.calls

import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.CancellationException
import com.sendbird.calls.SendBirdException
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.data.EncodedAuthInfo
import com.sendbird.calls.quickstart.compose.data.PrefStore

/** The sign-in steps shared by the splash, QR code and "Sign in with ID" screens. */
object SignIn {
    /**
     * Initializes the SDK with [appId], signs in [userId] and saves them for the next launch.
     * Returns `false` and shows the error as a toast if it fails.
     */
    suspend fun signIn(context: Context, appId: String, userId: String, accessToken: String?): Boolean {
        if (!CallsManager.init(context, appId)) return false
        return try {
            CallsManager.authenticate(userId, accessToken)
            PrefStore.appId = appId
            PrefStore.userId = userId
            PrefStore.accessToken = accessToken
            true
        } catch (e: Exception) {
            showError(context, e)
            false
        }
    }

    /** Signs in again with the user saved by the last sign-in. Returns `false` if there is none or it fails. */
    suspend fun autoSignIn(context: Context): Boolean {
        if (CallsManager.currentUser != null) return true
        val appId = PrefStore.appId ?: return false
        val userId = PrefStore.userId ?: return false
        if (!CallsManager.init(context, appId)) return false
        return try {
            CallsManager.authenticate(userId, PrefStore.accessToken)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e is SendBirdException && e.code in refusedCredentials) {
                PrefStore.clearUser()
                Toast.makeText(context, R.string.calls_sign_in_again, Toast.LENGTH_LONG).show()
            } else {
                showError(context, e)
            }
            false
        }
    }

    /**
     * Signs in with the sign-in information of a QR code or a `sendbird://` link,
     * signing out the current user first. Returns `null` if [encoded] is not valid sign-in information.
     */
    suspend fun signInWithEncodedAuthInfo(context: Context, encoded: String?): Boolean? {
        val info = EncodedAuthInfo.decode(encoded) ?: return null
        if (CallsManager.currentUser != null) CallsManager.deauthenticate()
        return signIn(context, info.appId, info.userId, info.accessToken)
    }

    private fun showError(context: Context, e: Exception) {
        // 400111: notifications must be turned on in Sendbird Dashboard to allow signing in from mobile.
        val message = if ((e as? SendBirdException)?.code == 400111) {
            context.getString(R.string.calls_invalid_notifications_setting_in_dashboard)
        } else {
            e.message.orEmpty()
        }
        if (message.isNotEmpty()) Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}

// Expired token, deactivated or missing user, invalid token, or revoked session.
private val refusedCredentials = setOf(400109, 400300, 400301, 400302, 400310)
