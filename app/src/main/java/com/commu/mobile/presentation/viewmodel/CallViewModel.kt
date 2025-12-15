package com.commu.mobile.presentation.viewmodel

import android.Manifest
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.commu.mobile.data.enums.UiEvent
import com.commu.mobile.data.enums.UiEvent.BackClick
import com.commu.mobile.data.enums.UiEvent.RequestPermission
import com.commu.mobile.data.enums.UiEvent.ToastMessage
import com.commu.mobile.data.repository.AgoraRepository
import com.commu.mobile.data.repository.call.CallRepository
import com.commu.mobile.data.repository.user.UserRepository
import com.commu.mobile.model.Call
import com.commu.mobile.model.CallStatus
import com.commu.mobile.model.User
import com.commu.mobile.presentation.events.CallScreenEvents
import com.commu.mobile.presentation.state.CallScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import io.agora.rtc2.IRtcEngineEventHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class CallViewModel @Inject constructor(
    private val agoraRepository: AgoraRepository,
    private val userRepository: UserRepository,
    private val callRepository: CallRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val callId: String = checkNotNull(savedStateHandle["callId"])
    private val otherUserId: String = checkNotNull(savedStateHandle["otherUserId"])
    private val otherUserName: String = checkNotNull(savedStateHandle["otherUserName"])

    val state = MutableStateFlow(CallScreenState())
    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()
    private var callTimeoutJob: Job? = null

    init {
        initAgora()
        collectFlows()
    }

    fun onEvent(event: CallScreenEvents) {
        when (event) {
            CallScreenEvents.OnCallAccept -> {
                sendUiEvent(RequestPermission(Manifest.permission.RECORD_AUDIO))
            }

            CallScreenEvents.OnCallDecline ->
                onCallDecline()

            CallScreenEvents.OnEndCallClick ->
                endCall(true)

            CallScreenEvents.OnMuteClick ->
                onMuteClick()

            CallScreenEvents.OnSpeakerClick ->
                onSpeakerClick()

            CallScreenEvents.OnVideoClick -> {}
            is CallScreenEvents.OnAudioPermissionResults ->
                if (event.granted) acceptCall() else {
                    sendUiEvent(ToastMessage("Please enable microphone permission in settings"))
                }

            CallScreenEvents.RequestAudioPermission -> {}
            CallScreenEvents.OnBackPress -> {
                val isIncoming = state.value.call.callerId != state.value.loggedInUser.id
                if (state.value.call.status == CallStatus.RINGING.raw && isIncoming) {
                    onCallDecline()
                } else {
                    endCall(true)
                }
            }
        }
    }

    private fun collectFlows() {
        viewModelScope.launch {
            val user = userRepository.loggedInUser.first()!!
            state.update {
                it.copy(
                    loggedInUser = user,
                    call = Call(
                        id = callId,
                        callerId = user.id,
                        receiverId = otherUserId,
                        callerName = user.name,
                        receiverName = otherUserName
                    )
                )
            }
            state.update { it.copy(isScreenLoading = false) }
        }
        viewModelScope.launch {
            combine(
                callRepository.getCall(callId),
                userRepository.getUser(otherUserId)
            ) { call, otherUser ->
                Pair(call, otherUser)
            }.onEach { (call, otherUser) ->
                // a call can be null only if the logged in user has request the call
                state.update { state ->
                    state.copy(
                        call = call ?: state.call,
                        otherUser = otherUser ?: User(id = otherUserId, otherUserName),
                    )
                }

                call?.let { call ->
                    if (
                        // receiver did not pick up the call, singling was sent by caller so this condition is only for receiver
                        (call.status == CallStatus.NO_ANSWER.raw && state.value.loggedInUser.id != call.callerId) ||
                        // receiver has declined call, singling was sent by receiver so this condition is only for caller
                        (call.status == CallStatus.DECLINED.raw && state.value.loggedInUser.id == call.callerId) ||
                        // call has canceled the call, singling was sent by caller so this condition is only for receiver
                        (call.status == CallStatus.CANCELED.raw && state.value.loggedInUser.id != call.callerId)
                    ) {
                        agoraRepository.leaveChannel()
                        navigateBack()
                    }
                }
                if (call == null) {
                    requestCall()
                }

                // TODO retrieve user remotely if other user is not in local storage

            }.launchIn(viewModelScope)
        }
    }


    private fun requestCall() {
        viewModelScope.launch {
            val res = callRepository.requestCall(state.value.call)
            if (res.isSuccess) {
                joinChannel()
            } else {
                sendUiEvent(ToastMessage("Something went wrong. Please try again later."))
                sendUiEvent(BackClick)
            }
        }

    }

    private fun startCallTimeout() {
        callTimeoutJob?.cancel()

        callTimeoutJob = viewModelScope.launch {
            delay(30_000)

            // If still ringing → timeout
            if (state.value.call.status == CallStatus.RINGING.raw) {
                onCallTimeout()
            }
        }
    }


    private fun onCallTimeout() {
        state.update {
            it.copy(
                call = it.call.copy(
                    status = CallStatus.NO_ANSWER.raw
                )
            )
        }
        viewModelScope.launch {
            callRepository.broadcastCallStatusUpdate(state.value.call, state.value.call.receiverId)
        }
        agoraRepository.leaveChannel()
        navigateBack()
    }

    private fun navigateBack() {
        viewModelScope.launch {
            delay(1500)
            sendUiEvent(BackClick)
        }
    }

    private fun initAgora() {
        val mRtcEventHandler = object : IRtcEngineEventHandler() {
            override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
                super.onJoinChannelSuccess(channel, uid, elapsed)
                println("user $uid Joined channel $channel")
            }

            override fun onUserJoined(uid: Int, elapsed: Int) {
                super.onUserJoined(uid, elapsed)
                observeOnUserJoined()
            }

            override fun onError(err: Int) {
                super.onError(err)
                Log.e("Agora", "error code $err")

            }

            override fun onUserOffline(uid: Int, reason: Int) {
                super.onUserOffline(uid, reason)
                // no need to send to backend cause the user who ended the call already did
                endCall(false)

            }
        }
        agoraRepository.init(mRtcEventHandler)
    }


    // this is valid for caller only
    private fun observeOnUserJoined() {
        state.update {
            it.copy(
                call = it.call.copy(
                    status = CallStatus.Connected.raw,
                    startedAt = Instant.now().toString()
                )
            )
        }

    }


    private fun onSpeakerClick() {
        state.update { it.copy(isOnSpeaker = !it.isOnSpeaker) }
        agoraRepository.setSpeakerEnabled(state.value.isOnSpeaker)
    }

    private fun onMuteClick() {
        state.update { it.copy(isMuted = !it.isMuted) }
        agoraRepository.muteLocalAudio(state.value.isMuted)
    }

    private fun onCallDecline() {
        state.update { state ->
            state.copy(
                call = state.call.copy(
                    status = CallStatus.DECLINED.raw
                )
            )
        }
        viewModelScope.launch {
            callRepository.broadcastCallStatusUpdate(state.value.call, state.value.call.callerId)
        }
        navigateBack()
    }


    private fun endCall(sendToBackend: Boolean) {
        agoraRepository.leaveChannel()
        val isRinging = state.value.call.status == CallStatus.RINGING.raw
        state.update { state ->
            state.copy(
                call = state.call.copy(
                    status = if (isRinging) CallStatus.CANCELED.raw else CallStatus.ENDED.raw,
                    endedAt = if (!isRinging) Instant.now().toString() else null
                )
            )
        }
        viewModelScope.launch {
            if (isRinging) {
                callRepository.broadcastCallStatusUpdate(
                    state.value.call,
                    state.value.call.receiverId
                )
            } else {
                callRepository.endCall(state.value.call, sendToBackend)
            }
        }
        navigateBack()
    }

    private fun acceptCall() {
        joinChannel()
    }

    private fun joinChannel() {
        val agoraToken = callRepository.agoraToken.value

        if (agoraToken != null) {
            agoraRepository.joinChannel(
                agoraToken.channelName,
                agoraToken.token,
                state.value.loggedInUser.id
            )

            state.update { it.copy(
                call = it.call.copy(
                    status = CallStatus.Connected.raw
                )
            ) }
        } else {
            Log.e("JoinAgotaChannel", "agora token is null")
            sendUiEvent(ToastMessage("Something went wrong. Please try again later."))
            sendUiEvent(BackClick)
        }
        startCallTimeout()
    }


    private fun sendUiEvent(event: UiEvent) {
        viewModelScope.launch {
            _uiEvent.send(event)
        }
    }

    fun setIsInPipMode(isInPipMode: Boolean) {
        state.update { it.copy(isInPipMode = isInPipMode) }


    }

}