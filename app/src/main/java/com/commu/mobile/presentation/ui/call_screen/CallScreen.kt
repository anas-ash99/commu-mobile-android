package com.commu.mobile.presentation.ui.call_screen

import android.app.Activity
import android.app.PictureInPictureParams
import android.os.Build
import android.util.Rational
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.PictureInPictureModeChangedInfo
import androidx.core.util.Consumer
import androidx.hilt.navigation.compose.hiltViewModel
import com.commu.mobile.R
import com.commu.mobile.data.enums.UiEvent
import com.commu.mobile.model.CallStatus
import com.commu.mobile.presentation.events.CallScreenEvents
import com.commu.mobile.presentation.ui.ObserveAsEvents
import com.commu.mobile.presentation.ui.call_screen.components.ConnectedScreen
import com.commu.mobile.presentation.ui.call_screen.components.RingingScreen
import com.commu.mobile.presentation.ui.chat_screen.components.PipCallUI
import com.commu.mobile.presentation.utils.IMediaPlayer
import com.commu.mobile.presentation.viewmodel.CallViewModel
import kotlinx.coroutines.delay


@Composable
fun CallScreen() {

    val viewModel = hiltViewModel<CallViewModel>()
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var seconds by remember { mutableLongStateOf(0L) }
    val activity = context as ComponentActivity
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onEvent(CallScreenEvents.OnAudioPermissionResults(granted))
    }

    DisposableEffect(activity) {
        val listener = Consumer<PictureInPictureModeChangedInfo> { info ->
            viewModel.setIsInPipMode(info.isInPictureInPictureMode)
        }
        activity.addOnPictureInPictureModeChangedListener(listener)
        onDispose { activity.removeOnPictureInPictureModeChangedListener(listener) }
    }
    //  Intercept the System "Back" Gesture
    BackHandler {
        viewModel.onEvent(CallScreenEvents.OnBackPress)

    }
    DisposableEffect(Unit) {
        onDispose { IMediaPlayer.stopSound() }
    }
    val callFormattedTime = remember(seconds) {
        val min = seconds / 60
        val sec = seconds % 60
        val hr = seconds / 3600
        if (hr.toInt() == 0) {
            "%02d:%02d".format(min, sec)
        } else {
            "%02d:%02d:%02d".format(hr, min, sec)
        }
    }
    LaunchedEffect(state.call.status) {
        val isIncoming = state.call.callerId != state.loggedInUser.id
        when {
            state.call.status == CallStatus.RINGING.raw && isIncoming ->
                IMediaPlayer.playDefaultRingtone(context)

            state.call.status == CallStatus.RINGING.raw && !isIncoming ->
                IMediaPlayer.playSound(context, R.raw.outgoing_sound, useSpeaker = false)

            else -> IMediaPlayer.stopSound()
        }
    }

    LaunchedEffect(state.isOnSpeaker) {
        IMediaPlayer.setAudioOutput(state.isOnSpeaker)
    }

    ObserveAsEvents(viewModel.uiEvent) { event ->
        when (event) {
            UiEvent.BackClick ->
                (context as? Activity)?.finish()

            is UiEvent.Navigation -> {}
            is UiEvent.ToastMessage ->
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()

            is UiEvent.RequestPermission -> launcher.launch(event.permission)
            else -> {}
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            seconds++
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F2027),
            Color(0xFF203A43),
            Color(0xFF2C5364)
        )
    )

    if (!state.isScreenLoading) {
        val text = when {
            state.call.status == CallStatus.Connected.raw -> callFormattedTime
            state.call.status == CallStatus.PENDING.raw -> "Pending..."
            state.call.status == CallStatus.NO_ANSWER.raw -> "No Answer"
            state.call.status == CallStatus.CANCELED.raw -> "Call Canceled"
            state.call.status == CallStatus.DECLINED.raw -> "Call Declined"
            state.call.status == CallStatus.ENDED.raw -> "Call Ended"
            state.call.status == CallStatus.RINGING.raw && state.loggedInUser.id != state.call.callerId -> "Incoming call ..."
            state.call.status == CallStatus.RINGING.raw && state.loggedInUser.id == state.call.callerId -> "Ringing..."
            else -> "Failure!"
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        )
        {
            Crossfade(
                targetState = state.call.status,
                animationSpec = tween(500),
                label = "CallState"
            ) { status ->
                when {
                    status == CallStatus.Connected.raw ||
                            (state.call.callerId == state.loggedInUser.id) ||
                            (status == CallStatus.ENDED.raw && state.call.callerId != state.loggedInUser.id) -> {
                        ConnectedScreen(
                            state = state,
                            text = text,
                            onEvent = viewModel::onEvent
                        )
                    }

                    else -> {
                        RingingScreen(
                            call = state.call,
                            text = text,
                            onDecline = { viewModel.onEvent(CallScreenEvents.OnCallDecline) },
                            onAccept = { viewModel.onEvent(CallScreenEvents.OnCallAccept) }
                        )
                    }
                }
            }

        }

    }
}


@Preview
@Composable
fun PreviewCallScreen() {
    MaterialTheme {
        CallScreen()
    }
}
