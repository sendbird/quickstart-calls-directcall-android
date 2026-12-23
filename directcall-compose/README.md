# Sendbird Calls DirectCall for Android — Jetpack Compose sample

This sample shows how to make and receive 1:1 voice and video calls with the
[Sendbird Calls SDK for Android](https://sendbird.com/docs/calls/v1/android/getting-started/about-calls-sdk)
in an app built with Jetpack Compose.
Its screens look the same as the `directcall-kotlin` sample, which is built with Android Views.

## Features

- Sign in with an application ID, user ID, and access token, a QR code from Sendbird Dashboard, or a `sendbird://` link
- Make voice and video calls
- Receive calls through push notifications, also when the app is not running or the device is locked
- Call screen: mute, camera on/off, camera switch, audio output, network quality and call duration
- Keep the call running in the background with a foreground service and a call notification
- Call history and settings

## Requirements

- Android Studio 2025.3 or higher (Android Gradle Plugin 9.1 support)
- JDK 17 or higher
- Android SDK Platform 37 and the included Gradle 9.8.2 wrapper
- Android 7.0 (API level 24) or higher
- A Sendbird application with Calls enabled, and at least two users

## Run the sample

1. Open this `directcall-compose` folder in Android Studio.
2. Run the `app` configuration on two devices.
3. Sign in on each device: tap **Sign in with QR code** and scan the QR code from the Calls studio on Sendbird Dashboard,
   or tap **Sign in with ID** and enter your application ID, a user ID, and the access token of the user.
4. Enter the other user's ID and tap the video call or voice call button.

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

- **Sign-in fails.** Check that the user belongs to the application you selected. Copy only the value of `access_token` from that user’s file, without the quotes. If the token was revoked, enter a new one.
- **The CLI cannot save the token.** Choose a new file path for `--secret-output` in a private directory outside the repository. If the user already exists, use the saved token or issue a new one in the dashboard.
- **Calls is unavailable.** Confirm that Calls is enabled for the same test application in the Sendbird Dashboard.

## Receive calls through push notifications

Without push notifications, calls ring only while the app is running. To receive calls at any time:

1. Create a Firebase project, add an Android app with your application ID, and replace `app/google-services.json` with its file.
2. Change `applicationId` in `app/build.gradle.kts` to the same package name.
3. Register the FCM credentials of the Firebase project for your application on Sendbird Dashboard.

The app registers the device's FCM token when a user signs in and unregisters it when the user signs out.

## Where the SDK is used

All calls to the SDK are marked with `// [Calls]`.

| File | What it shows |
|---|---|
| `calls/CallsManager.kt` | `SendBirdCall.init()`, `authenticate()`, `deauthenticate()`, `registerPushToken()`, `dial()`, receiving `onRinging()` |
| `calls/DirectCallSession.kt` | `DirectCallListener`, `accept()`, `end()`, mute, camera, audio output, connection quality, video views |
| `calls/CallVideoViews.kt` | Creating `SendBirdVideoView`s for the call screen |
| `calls/CallHistory.kt` | Loading call logs with `DirectCallLogListQuery` |
| `calls/SignIn.kt` | Signing in with the saved user (splash screen), a QR code, a `sendbird://` link or a typed-in ID |
| `push/CallFirebaseMessagingService.kt` | Passing FCM messages to `SendBirdCall.handleFirebaseMessageData()` |
| `service/CallService.kt` | The foreground service and call notifications (incoming and ongoing) |
| `ui/call/DirectCallVideoView.kt` | Showing a `SendBirdVideoView` in Compose with `AndroidView` |
| `ui/call/CallScreen.kt` | The call screen built from `DirectCallSession` state |

## How a call flows through the app

- `CallsManager` keeps the call in progress (`activeSession`), not the screen. The call continues when the call screen
  is closed or the app goes to the background.
- `CallService` watches `activeSession` and shows an incoming call notification (Decline / Accept, full-screen over
  the lock screen) or an ongoing call notification (End). It stops when the call ends.
- Tapping a notification opens `MainActivity`, which shows the call screen of that call and answers it for Accept.
  The notification uses an activity-alias that is not exported: other apps can also start `MainActivity`, which is
  exported for the launcher, but they cannot make it show or answer a call.
