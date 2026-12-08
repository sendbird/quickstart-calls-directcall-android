package com.sendbird.calls.quickstart.compose.ui.call

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sendbird.calls.AudioDevice
import com.sendbird.calls.quickstart.compose.R
import com.sendbird.calls.quickstart.compose.calls.DirectCallPhase
import com.sendbird.calls.quickstart.compose.calls.DirectCallState
import com.sendbird.calls.quickstart.compose.ui.common.StateImageButton

/** The buttons at the bottom of the call screen. They depend on the phase of the call. */
@Composable
fun CallControls(
    call: DirectCallState,
    onAccept: () -> Unit,
    onEnd: () -> Unit,
    onMicrophoneEnabledChange: (Boolean) -> Unit,
    onVideoEnabledChange: (Boolean) -> Unit,
    onSelectAudioDevice: (device: AudioDevice, fallback: AudioDevice?) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (call.phase) {
        // An incoming call: decline on the left, accept on the right.
        DirectCallPhase.RINGING -> Row(modifier.fillMaxWidth().padding(bottom = 40.dp)) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                StateImageButton(R.drawable.btn_call_end, stringResource(R.string.calls_decline), onEnd)
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                StateImageButton(
                    image = if (call.isVideoCall) R.drawable.btn_call_video_accept else R.drawable.btn_call_voice_accept,
                    contentDescription = stringResource(R.string.calls_accept),
                    onClick = onAccept,
                )
            }
        }

        // Accepted and connecting: only the decline button.
        DirectCallPhase.ACCEPTING -> Box(
            modifier
                .fillMaxWidth()
                .padding(start = 60.dp, end = 60.dp, bottom = 40.dp),
            contentAlignment = Alignment.Center,
        ) {
            StateImageButton(R.drawable.btn_call_decline, stringResource(R.string.calls_decline), onEnd)
        }

        DirectCallPhase.DIALING, DirectCallPhase.CONNECTED -> Column(
            modifier
                .fillMaxWidth()
                .padding(start = 60.dp, end = 60.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                StateImageButton(
                    image = R.drawable.btn_audio_off,
                    selectedImage = R.drawable.btn_audio_off_selected,
                    selected = !call.isLocalAudioEnabled,
                    contentDescription = stringResource(R.string.calls_mute),
                    onClick = { onMicrophoneEnabledChange(!call.isLocalAudioEnabled) },
                    modifier = Modifier.align(Alignment.CenterStart),
                )
                if (call.isVideoCall) {
                    StateImageButton(
                        image = R.drawable.btn_video_off,
                        selectedImage = R.drawable.btn_video_off_selected,
                        selected = !call.isLocalVideoEnabled,
                        contentDescription = stringResource(R.string.calls_turn_off_video),
                        onClick = { onVideoEnabledChange(!call.isLocalVideoEnabled) },
                        modifier = Modifier.align(Alignment.Center),
                    )
                } else {
                    SpeakerphoneButton(call, onSelectAudioDevice, Modifier.align(Alignment.Center))
                }
                BluetoothButton(call, onSelectAudioDevice, Modifier.align(Alignment.CenterEnd))
            }
            StateImageButton(R.drawable.btn_call_end, stringResource(R.string.calls_end), onEnd)
        }

        DirectCallPhase.ENDING, DirectCallPhase.ENDED -> Unit
    }
}

/** Turns the speakerphone on or off. Turning it off goes back to a wired headset, or else the earpiece. */
@Composable
private fun SpeakerphoneButton(
    call: DirectCallState,
    onSelectAudioDevice: (device: AudioDevice, fallback: AudioDevice?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSelected = call.currentAudioDevice == AudioDevice.SPEAKERPHONE
    StateImageButton(
        image = R.drawable.btn_speaker,
        selectedImage = R.drawable.btn_speaker_selected,
        disabledImage = R.drawable.btn_speaker_disabled,
        selected = isSelected,
        enabled = isSelected || AudioDevice.SPEAKERPHONE in call.availableAudioDevices,
        contentDescription = stringResource(R.string.calls_speakerphone),
        onClick = {
            if (isSelected) {
                onSelectAudioDevice(AudioDevice.WIRED_HEADSET, AudioDevice.EARPIECE)
            } else {
                onSelectAudioDevice(AudioDevice.SPEAKERPHONE, null)
            }
        },
        modifier = modifier.size(64.dp),
    )
}

/**
 * Turns a Bluetooth headset on or off. Turning it off goes back to a wired headset, or else
 * the earpiece for a voice call and the speakerphone for a video call.
 */
@Composable
private fun BluetoothButton(
    call: DirectCallState,
    onSelectAudioDevice: (device: AudioDevice, fallback: AudioDevice?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSelected = call.currentAudioDevice == AudioDevice.BLUETOOTH
    StateImageButton(
        image = R.drawable.btn_bluetooth,
        selectedImage = R.drawable.btn_bluetooth_selected,
        disabledImage = R.drawable.btn_bluetooth_disabled,
        selected = isSelected,
        enabled = isSelected || AudioDevice.BLUETOOTH in call.availableAudioDevices,
        contentDescription = stringResource(R.string.calls_bluetooth),
        onClick = {
            if (isSelected) {
                val fallback = if (call.isVideoCall) AudioDevice.SPEAKERPHONE else AudioDevice.EARPIECE
                onSelectAudioDevice(AudioDevice.WIRED_HEADSET, fallback)
            } else {
                onSelectAudioDevice(AudioDevice.BLUETOOTH, null)
            }
        },
        modifier = modifier.size(64.dp),
    )
}
