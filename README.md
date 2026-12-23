# Sendbird Calls for Android Quickstart

![Platform](https://img.shields.io/badge/platform-ANDROID-orange.svg)
![Languages](https://img.shields.io/badge/language-kotlin-orange.svg)

[![Download:
Google Play](https://lh3.googleusercontent.com/cjsqrWQKJQp9RFO7-hJ9AfpKzbUb_Y84vXfjlP0iRHBvladwAfXih984olktDhPnFqyZ0nu9A5jvFwOEQPXzv7hr3ce3QVsLN8kQ2Ao=s0)](https://play.google.com/store/apps/details?id=com.sendbird.calls.quickstart)

## Introduction

Sendbird Calls SDK for Android is used to initialize, configure, and build voice and video calling functionality into your Android client app. In this repository, you will find the steps you need to take before implementing the Calls SDK into a project, and a sample app which contains the code for implementing voice and video call.

### More about Sendbird Calls for Android

Find out more about Sendbird Calls for Android on [Calls for Android doc](https://sendbird.com/docs/calls/v1/android/getting-started/about-calls-sdk). If you need any help in resolving any issues or have questions, visit [our community](https://community.sendbird.com).

<br />

## Sample apps

This repository has three sample apps. Each folder is a standalone Gradle project, so open the folder you want in Android Studio.

| Folder | UI | Language |
|---|---|---|
| [`directcall-compose`](directcall-compose) | Jetpack Compose | Kotlin |
| [`directcall-kotlin`](directcall-kotlin) | Android Views | Kotlin |
| [`directcall-java`](directcall-java) | Android Views | Java |

### Jetpack Compose sample

[`directcall-compose`](directcall-compose) is built with Jetpack Compose and has the same screens as `directcall-kotlin`. It requires Android Studio 2025.3 or higher, JDK 17 or higher, and Android 7.0 (API level 24) or higher. You don't need to change the source code to specify the application ID: sign in on the app with the QR code from the Calls studio on Sendbird Dashboard, or with your application ID, user ID, and access token. The calls to the SDK are gathered in its `calls/` package and marked with `// [Calls]`. See [directcall-compose/README.md](directcall-compose/README.md) for details.

<br />

## Before getting started

This section shows you the prerequisites you need for testing Sendbird Calls for Android sample app.

### Requirements

Set the Gradle JDK to **JDK 17** in Android Studio. Install the Android SDK Platform listed for your sample and use its included Gradle wrapper. Choose two devices or emulators that meet the minimum Android version.

| Sample | Minimum Android version | Android SDK Platform | Gradle wrapper |
|---|---|---|---|
| directcall-java | Android 5.0 (API 21) | 33 | 7.5 |
| directcall-kotlin | Android 7.0 (API 24) | 35 | 8.6 |
| directcall-compose | Android 7.0 (API 24) | 37 | 9.8.2 |

For more details on **installing and configuring the Calls SDK for Android**, refer to [Calls for Android doc](https://sendbird.com/docs/calls/v1/android/getting-started/install-calls-sdk#2-step-2-install-the-calls-sdk).

<br />

## Getting started

If you would like to try the sample app specifically fit to your usage, you can do so by following the steps below.

### Create a Sendbird application

 1. Login or Sign-up for an account on [Sendbird Dashboard](https://dashboard.sendbird.com).
 2. Create or select a calls-enabled application on the dashboard.
 3. Note your Sendbird application ID for future reference.

### Create test users

**Keep sign-in without a token off.** This is the default (**Settings > Application > Security > Access token permission > Deny login**). The sample signs in with a user ID and an access token. Choose one method to create two users, `caller` and `callee`, in the same test application.

- **With the dashboard**: open your test application in the [Sendbird Dashboard](https://dashboard.sendbird.com), go to **Users**, create both users, and issue a separate access token for each.
- **With the [Sendbird CLI](https://tools.docs.sendbird.com/readme/quickstart)** 0.7.0 or later: sign in, and then find the ID of your organization and of your test application. The email address of your Sendbird account must be verified. The CLI requires Node.js 22.23.4+ (22.x) or 24.22.1+ (24.x).

```bash
npm install -g @sendbird/cli@latest

sendbird login
sendbird org list
sendbird app list
```

Replace `YOUR_ORG_ID` and `YOUR_APP_ID` with the IDs of your organization and test application. Run one command per missing user. Each `--secret-output` path must point to a new file. Copy the `access_token` from each private file to the matching device and delete the files after testing.

```bash
sendbird chat user create --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --user-id caller --nickname caller --issue-access-token true --secret-output ~/sendbird-caller.json --yes
sendbird chat user create --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --user-id callee --nickname callee --issue-access-token true --secret-output ~/sendbird-callee.json --yes
```

Sign in as `caller` on one device and `callee` on another using each user’s own token. The sample saves the token on the device and signs in automatically after the app restarts. Signing out deletes it.

The sample stores the access token in app-private preferences for convenience. **In production, obtain user tokens from your server**, which issues them through the Platform API. Follow your app’s secure storage policy and renew expired tokens through your server. Never embed a Platform API token in the app.

Before you launch your app, make sure that **Access token permission** is **Deny login**, and [authenticate users with a token](https://sendbird.com/docs/security/documentation/app/user-authentication).

### Troubleshooting

- **The Kotlin Views sample cannot get a push token.** It requests a Firebase Cloud Messaging (FCM) token before signing in. Check your network connection and use a device or emulator with Google Play services.
- **Sign-in fails.** Check that the user belongs to the application you selected. Copy only the value of `access_token` from that user’s file, without the quotes. If the token was revoked, enter a new one.
- **The CLI cannot save the token.** Choose a new file path for `--secret-output` in a private directory outside the repository. If the user already exists, use the saved token or issue a new one in the dashboard.
- **Calls is unavailable.** Confirm that Calls is enabled for the same test application in the Sendbird Dashboard.

### Specify the Application ID

- **Kotlin** — Replace `YOUR_APPLICATION_ID` in the `APP_ID` constant in [BaseApplication.kt](directcall-kotlin/app/src/main/java/com/sendbird/calls/quickstart/BaseApplication.kt) with your test application ID.
- **Java** — Replace `YOUR_APPLICATION_ID` in the `APP_ID` constant in [BaseApplication.java](directcall-java/app/src/main/java/com/sendbird/calls/quickstart/BaseApplication.java) with your test application ID.
- **Compose** — Enter the application ID on the sign-in screen.

### Build and run the sample app

Build and run the same sample on two devices or emulators. Sign in with a different test user on each device.

For more detail on how to build and run an Android application, refer to [Android Documentation](https://developer.android.com/studio/run).

<br />

## Build with Claude Code or Codex

> **Already added the Sendbird marketplace?** If it points to `sendbird/sendbird-plugins`, skip the marketplace add command below. If it points to an older source, remove that source with `claude plugin marketplace remove sendbird` or `codex plugin marketplace remove sendbird` before adding the current one. See the [plugin installation guide](https://tools.docs.sendbird.com/plugins/client).

The [Sendbird Client Plugin](https://tools.docs.sendbird.com/plugins/client) is Sendbird's official plugin for Claude Code and Codex. It adds Sendbird Chat, UIKit, and Calls (1-to-1 voice and video calls) to iOS, Android, React, and React Native apps, writing code from Sendbird documentation and the Sendbird SDK installed in your project. Its source is at [sendbird/sendbird-client-plugin](https://github.com/sendbird/sendbird-client-plugin).

The [Sendbird CLI plugin](https://tools.docs.sendbird.com/plugins/cli) signs you in to Sendbird and manages your apps, users, and channels, and the Client Plugin can take the App ID from the app you choose there. The CLI plugin needs Node.js, and its setup installs the Sendbird CLI with npm if it is missing. See the [CLI plugin guide](https://tools.docs.sendbird.com/plugins/cli) for the supported Node.js versions.

In Claude Code:

```bash
claude plugin marketplace add sendbird/sendbird-plugins
claude plugin install sendbird-client@sendbird
claude plugin install sendbird-cli@sendbird
```

Open this sample's folder in a new session and run `/sendbird-cli:sendbird-setup` to sign in and choose your app. Then ask for a feature, for example "make incoming calls ring when the app is in the background".

In Codex:

```bash
codex plugin marketplace add sendbird/sendbird-plugins
codex plugin add sendbird-client@sendbird
codex plugin add sendbird-cli@sendbird
```

Start a new session. When Codex shows **Hooks need review**, choose **Review hooks**, check what each hook runs, and press `t` to trust them. Then call `$sendbird-cli:sendbird-setup` in this sample's folder to sign in and choose your app, and ask for a feature, for example "make incoming calls ring when the app is in the background".

The Client Plugin runs local shell scripts as hooks. Review [What runs on your machine](https://github.com/sendbird/sendbird-client-plugin#what-runs-on-your-machine) before installing.

<br />

## Making your first call

### How to make a call

1. Log in to the sample app on the primary device as `caller` with that user’s access token.
2. Log in to the sample app on the secondary device as `callee` with that user’s access token. Alternatively, you can also use the Calls widget found on the Calls dashboard to log in as the `callee`.
3. On the primary device, specify the user ID of the `callee` and initiate a call.
4. If all steps are followed correctly, an incoming call notification will appear on the device of the `callee`.
5. Reverse the roles. Initiate a call from the other device.
6. If the two testing devices are near each other, use headphones to make a call to prevent audio feedback.

<br />

## Advanced

### Create a local video view before accepting an incoming call

You can create how the current user’s local video view will show on the screen before accepting an incoming call. Follow the steps below to customize the current user’s local video view:

1. Start your call activity with an incoming call ID in the `onRinging()` method within the class where you implement code for receiving a call. 
2. Get the `DirectCall` object with the incoming call ID within the `onCreate()` method of the call activity class.
3. Get the `SendBirdVideoView` object from the `xml` file of your call activity to add a local video view.
4. Call the `DirectCall.setLocalVideoView()` method by using the `SendBirdVideoView` object within the call activity class.

```kotlin
// {YourApplication}.kt
SendBirdCall.addListener("${UUID.randomUUID()}", object : SendBirdCallListener() {
                override fun onInvitationReceived(invitation: RoomInvitation) {}

                override fun onRinging(call: DirectCall) {
                    ...

                    val intent = Intent(applicationContext, YourCallActivity::class.java)
                    intent.putExtra("EXTRA_INCOMING_CALL_ID", call.getCallId())
                    ...

                    applicationContext.startActivity(intent)
                }
            })

// {YourCallActivity}.kt
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
        ...

    val callId = intent.getStringExtra("EXTRA_INCOMING_CALL_ID")
    val call = SendBirdCall.getCall(callId)
    ...
    
    val localVideoView = findViewById(R.id.video_view_fullscreen)
    call.setLocalVideoView(localVideoView)
}
```

```xml
// {activity_your_call}.xml
<?xml version="1.0" encoding="utf-8"?>
<RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
                android:layout_width="match_parent"
                android:layout_height="match_parent">
                ...
                <com.sendbird.calls.SendBirdVideoView
                      android:id="@+id/video_view_fullscreen"
                      android:layout_width="match_parent"
                      android:layout_height="match_parent" />
                ...
</RelativeLayout>
```

<br />

### Sound Effects

You can use different sound effects to enhance the user experience for events that take place while using Sendbird Calls.

To add sound effects, use the `SendBirdCall.Options.addDirectCallSound(SendBirdCall.SoundType soundType, int resId)` method for the following events: dialing, ringing, reconnecting, and reconnected. Remember to set sound effects before the mentioned events occur. To remove sound effects, use the `SendBirdCall.Options.removeDirectCallSound(SendBirdCall.SoundType soundType)` method.

```kotlin
// Play on a caller’s side when making a call.
SendBirdCall.Options.addDirectCallSound(SendBirdCall.SoundType.DIALING, R.raw.dialing)
// Play on a callee’s side when receiving a call.
SendBirdCall.Options.addDirectCallSound(SendBirdCall.SoundType.RINGING, R.raw.ringing)
// Play when a connection is lost, but the SDK immediately attempts to reconnect.
SendBirdCall.Options.addDirectCallSound(SendBirdCall.SoundType.RECONNECTING, R.raw.reconnecting)
// Play when the connection is re-established.
SendBirdCall.Options.addDirectCallSound(SendBirdCall.SoundType.RECONNECTED, R.raw.reconnected)
```

To make the dialing sound play when the device is on silent or vibrate mode, use the method below.

```kotlin
SendBirdCall.Options.setDirectCallDialingSoundOnWhenSilentOrVibrateMode(true)
```

<br />

## Reference

For further detail on Sendbird Calls for Android, refer to [Sendbird Calls SDK for Android README](https://github.com/sendbird/sendbird-calls-android/blob/master/README.md).
