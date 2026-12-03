package com.sendbird.calls.quickstart.compose

import android.app.Application
import com.sendbird.calls.quickstart.compose.calls.CallsManager
import com.sendbird.calls.quickstart.compose.data.PrefStore

class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PrefStore.init(this)

        // [Calls] Initialize the SDK as early as possible so that incoming calls can be received.
        // The application ID is saved on sign in. Until then, the SDK is initialized on the sign-in screen.
        PrefStore.appId?.let { appId -> CallsManager.init(this, appId) }
    }
}
