package com.commu.mobile.presentaion.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.commu.mobile.data.db.Data.loggedInUser
import com.commu.mobile.data.network.WebSocketClient
import com.commu.mobile.data.repository.AgoraRepository
import com.commu.mobile.data.repository.CallRepository
import com.commu.mobile.data.repository.UserRepository
import com.commu.mobile.model.Call
import com.commu.mobile.model.User
import com.commu.mobile.model.WsMessage
import com.commu.mobile.presentaion.events.CallScreenEvents
import com.commu.mobile.presentaion.state.CallScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import javax.inject.Inject

@HiltViewModel
class CallViewModel @Inject constructor(
    private val agoraRepository: AgoraRepository,
    private val webSocketClient: WebSocketClient,
    private val userRepository: UserRepository,
    private val callRepository: CallRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val callId = savedStateHandle["callId"] ?: ""
    val state = MutableStateFlow(CallScreenState())
    val call = MutableStateFlow<Call?>(null)
    val user = MutableStateFlow<User?>(null)

    init {
        viewModelScope.launch {
            callRepository.getCallLocally(callId).collect { fetchedCall ->
                call.value = fetchedCall

                // Safely handle loggedInUser
                val currentUserId = loggedInUser?.id
                if (fetchedCall != null && currentUserId != null) {
                    val userId = if (fetchedCall.callerId != currentUserId) {
                        fetchedCall.callerId
                    } else {
                        fetchedCall.receiverId
                    }

                    userRepository.getUser(userId).collect { fetchedUser ->
                        user.value = fetchedUser
                        if (userId == currentUserId) {
                            state.update {
                                it.copy(isOngoingCallUiShown = true)
                            }
                        }
                        print("user: " + user.value)
                    }


                }
            }
        }
    }

    fun onEvent(event: CallScreenEvents) {
        when (event) {
            CallScreenEvents.OnCallAccept -> {
                state.update { body ->
                    body.copy(
                        isOngoingCallUiShown = true,
                        callStatus = "talking"
                    )
                }
            }

            CallScreenEvents.OnCallDecline -> {
                state.update { body ->
                    body.copy(
                        shouldNavigateBack = true
                    )
                }
            }
        }
    }

    fun acceptCall() {
        viewModelScope.launch {
            val wsMsg = WsMessage(
                type = "accept_call",
                data = ""
            )
            webSocketClient.sendMessage(
                Json.encodeToJsonElement(wsMsg).toString(),
                ""
            )
        }
    }
}