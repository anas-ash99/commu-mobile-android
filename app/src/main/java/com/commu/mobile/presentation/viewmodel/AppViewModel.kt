package com.commu.mobile.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.commu.mobile.data.enums.AppScreen
import com.commu.mobile.data.enums.UiEvent
import com.commu.mobile.data.network.WebSocketClient
import com.commu.mobile.data.network.WebSocketEvent
import com.commu.mobile.data.repository.call.CallRepository
import com.commu.mobile.data.repository.chat.MessageRepository
import com.commu.mobile.data.repository.user.UserRepository
import com.commu.mobile.model.Message
import com.commu.mobile.model.User
import com.commu.mobile.presentation.state.MainScreenState
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val webSocketClient: WebSocketClient,
    private val messageRepository: MessageRepository,
    private val callRepository: CallRepository
) : ViewModel() {
    private val _state = MutableStateFlow(MainScreenState(isUserLoading = true))
    val state = _state.asStateFlow()
    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        collectFlows()
    }

    fun collectFlows() {
        viewModelScope.launch {
            combine(
                userRepository.loggedInUser,
                userRepository.getAllUsers(),

                ) { loggedInUser, allUsers ->
                Pair(loggedInUser, allUsers)
            }.onEach { data ->
                _state.update {
                    it.copy(
                        loggedInUser = data.first,
                        allUsers = data.second,
                        isUserLoading = false
                    )
                }
                syncFcmToken()
                connectWs()
                collectWsEvent()
            }.launchIn(viewModelScope)
        }
    }

    fun syncFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM_DEBUG", "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener
            }

            // 2. Get new FCM registration token
            val token = task.result

            viewModelScope.launch {
                userRepository.syncFcmToken(token)
            }
            // 3. Log it (Search for "FCM_TOKEN" in Logcat)
            Log.d("FCM_TOKEN", token)
        }
    }


    fun connectWs() {
        _state.value.loggedInUser?.let {
            webSocketClient.clientId = it.id
            webSocketClient.connect()
        }
    }

    private fun collectWsEvent() {
        viewModelScope.launch {

            webSocketClient.event.collect { event ->
                println("new web socket message $event")
                when (event) {
                    is WebSocketEvent.NewChatMessage ->
                        handelReceivingChatMessage(event.msg)

                    is WebSocketEvent.OnlineStatusChange ->
                        handelStatusMessage(event.userID, event.isOnline)

                    is WebSocketEvent.UpdateUser -> {
                        launch {
                            userRepository.saveUser(event.user)
                        }
                    }
                    is WebSocketEvent.NewCallRequest -> {
                        callRepository.saveAgoraToken(event.callWithToken.tokenRequest)
                        callRepository.saveCallLocally(event.callWithToken.call)
                        if (event.callWithToken.call.receiverId == state.value.loggedInUser!!.id) {
                            sendUiEvent(
                                UiEvent.NavigateToCallActivity(
                                    event.callWithToken.call.id,
                                    event.callWithToken.call.callerName,
                                    event.callWithToken.call.callerId
                                )
                            )
                        }
                    }

                    is WebSocketEvent.NewCallResponse -> {}
                    is WebSocketEvent.NewAgoraToken -> callRepository.saveAgoraToken(event.token)
                    is WebSocketEvent.UpdateCallStatus -> launch {
                        callRepository.updateCallStatus(
                            event.callId,
                            event.callStatus
                        )
                    }
                }
            }
        }
    }


    fun sendUiEvent(event: UiEvent) {
        viewModelScope.launch {
            _uiEvent.send(event)
        }
    }

    private fun handelReceivingChatMessage(message: Message) {
        viewModelScope.launch {
            messageRepository.saveMessage(message)
        }
    }

    private fun handelStatusMessage(userId: String, status: Boolean) {
        viewModelScope.launch {
            userRepository.setOnlineStatus(userId, status)
        }
    }

    fun ping() {
        _state.value.loggedInUser?.let {
            viewModelScope.launch {
                webSocketClient.sendMessage("")
            }
        }
    }

    fun saveUser(user: User) {
        viewModelScope.launch {
            userRepository.saveUser(user)
        }
    }


}