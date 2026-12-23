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

[`directcall-compose`](directcall-compose) is built with Jetpack Compose and has the same screens as `directcall-kotlin`. It requires Android Studio 2025.3 or higher, JDK 17 or higher, and Android 7.0 (API level 24) or higher. You don't need to change the source code to specify the application ID: sign in on the app with the QR code from the Calls studio on Sendbird Dashboard, or with your application ID and a user ID. The calls to the SDK are gathered in its `calls/` package and marked with `// [Calls]`. See [directcall-compose/README.md](directcall-compose/README.md) for details.

<br />

## Before getting started

This section shows you the prerequisites you need for testing Sendbird Calls for Android sample app.

### Requirements

The minimum requirements for Calls SDK for Android sample are:

- Android 4.1 (API level 16) or higher
- Java 8 or higher
- Gradle 3.4.0 or higher
- Calls SDK for Android 1.5.1 or higher

For more details on **installing and configuring the Calls SDK for Android**, refer to [Calls for Android doc](https://sendbird.com/docs/calls/v1/android/getting-started/install-calls-sdk#2-step-2-install-the-calls-sdk).

<br />

## Getting started

If you would like to try the sample app specifically fit to your usage, you can do so by following the steps below.

### Create a Sendbird application

 1. Login or Sign-up for an account on [Sendbird Dashboard](https://dashboard.sendbird.com).
 2. Create or select a calls-enabled application on the dashboard.
 3. Note your Sendbird application ID for future reference.

### Create test users

 1. On the Sendbird dashboard, navigate to the **Users** menu.
 2. Create at least two new users: one as a `caller`, and the other as a `callee`. Issue an access token for each user.
 3. Note the `user_id` and the access token of each user for future reference.

### Check how users sign in

**Keep sign-in without a token off.** This is the default (**Settings > Application > Security > Access token permission > Deny login**). The sample signs in with a user ID and an access token. Create test users with an access token in a test application:

- **With the dashboard**: open your test application in the [Sendbird Dashboard](https://dashboard.sendbird.com), go to **Users**, create a user, and issue an access token for the user.
- **With the [Sendbird CLI](https://tools.docs.sendbird.com/readme/quickstart)** 0.7.0 or later: sign in, and then find the ID of your organization and of your test application. The email address of your Sendbird account must be verified. The CLI requires Node.js 22.23.4+ (22.x) or 24.22.1+ (24.x).

```bash
npm install -g @sendbird/cli@latest

sendbird login
sendbird org list
sendbird app list
```

Replace `YOUR_ORG_ID` and `YOUR_APP_ID` in the next command. Make sure that `YOUR_APP_ID` is the ID of a test application, not a production application. The command saves the response, which contains the `access_token` of the new user, to a file. Delete the file when you no longer need it:

```bash
sendbird chat user create --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --user-id USER_ID --nickname NICKNAME --issue-access-token true --secret-output ~/sendbird-test-user.json --yes
```

Enter the user ID and the access token on the sign-in screen. The sample does not save the token on the device, so enter it again after the app restarts. For the same reason, a user who needs a token may not be able to answer a call from a push notification that restarts the app. A production app gets a new token from your server in that case.

**In production, your app must get the token of the signed-in user from your own server**, which issues it with the Platform API. Never put a Platform API token in your app.

Before you launch your app, make sure that **Access token permission** is **Deny login**, and [authenticate users with a token](https://sendbird.com/docs/security/documentation/app/user-authentication).

### Specify the Application ID

To run the sample Android app on the Sendbird application specified earlier, your Sendbird application ID must be specified. On the sample client app’s source code, replace `SAMPLE_APP_ID` with `APP_ID` which you can find on your Sendbird application information. 

This step is for `directcall-kotlin` and `directcall-java`. In `directcall-compose`, enter the application ID on the sign-in screen instead.

```java
public class BaseApplication extends Application {
    ...
    
    private static final String APP_ID = "SAMPLE_APP_ID";
    ...
    
}
```

### Build and run the sample app

1. Build and run the sample app on your Android device.
2. Install the application onto at least two separate devices for each test user you created earlier.
3. If there are no two devices available, you can use an emulator to run the application instead.

For more detail on how to build and run an Android application, refer to [Android Documentation](https://developer.android.com/studio/run).

<br />

## Build with Claude Code or Codex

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

1. Log in to the sample app on the primary device with the user ID set as the `caller`.
2. Log in to the sample app on the secondary device using the ID of the user set as the `callee`. Alternatively, you can also use the Calls widget found on the Calls dashboard to log in as the `callee`.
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
