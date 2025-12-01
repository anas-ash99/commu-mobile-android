package com.commu.mobile.presentaion.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.commu.mobile.data.repository.UserRepository
import com.commu.mobile.data.db.Data.loggedInUser
import com.commu.mobile.data.enums.WsMessageType
import com.commu.mobile.data.network.WebSocketClient
import com.commu.mobile.data.repository.MessageRepository
import com.commu.mobile.model.Call
import com.commu.mobile.model.Message
import com.commu.mobile.model.OnlineMessage
import com.commu.mobile.model.User
import com.commu.mobile.model.WsMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val webSocketClient: WebSocketClient,
    private val messageRepository: MessageRepository
) : ViewModel() {

    val allUsers = userRepository.getAllUsers()

    var loggedUser: User? = userRepository.getLoggedInUser()

    init {
        loggedInUser = loggedUser
    }

    fun connectWs() {
        webSocketClient.connect(loggedInUser!!.id) { handelOnReceiveMessages(it) }
    }

    private fun handelOnReceiveMessages(wsMessage: String) {
        val message = Json.decodeFromString<WsMessage>(wsMessage)
        when (WsMessageType.fromValue(message.type)) {

            WsMessageType.UPDATE_USER -> {
                val user = Json.decodeFromString<User>(message.data)
                viewModelScope.launch {
                    userRepository.updateFriendLocally(user)
                }
            }

            WsMessageType.CHAT_MESSAGE -> handelReceivingChatMessage(message.data)

            WsMessageType.CREATE_CALL -> {
                val call = Json.decodeFromString<Call>(message.data)
//                if (call.receiverId == loggedInUser!!.id && call.status == "calling") {
////                        state.update { body ->
////                            body.copy(
////                                isReceivingCallUiShown = true
////                            )
////                        }
//                    state.update { body ->
//                        body.copy(
//                            navigationState = AppScreen.CALL_SCREEN.name + "/" + call.id
//                        )
//                    }
//                }
            }

            WsMessageType.IM_ONLINE -> handelStatusMessage(message.data, true)
            WsMessageType.USER_GOES_OFFLINE -> handelStatusMessage(message.data, false)
            WsMessageType.REQUEST_CALL -> {}
            null -> {}
        }


    }

    private fun handelReceivingChatMessage(message: String){

        val chatMessage = Json.decodeFromString<Message>(message)
//        if (chats.first().indexOfFirst { chat -> chat.id == chatMessage.chatId } == -1) {
//            createNewChat(chatMessage)
//        }
        viewModelScope.launch {
            messageRepository.saveMessage(chatMessage)
        }
    }
    private fun handelStatusMessage(message: String, status: Boolean) {
        try {
            val onlineMessage = Json.decodeFromString<OnlineMessage>(message)
//            println("${onlineMessage.userId} is now ${if (status) "online" else "offline"}")
            viewModelScope.launch {
                userRepository.setOnlineStatus(onlineMessage.userId, status)
            }
        } catch (e: Exception) {
            Log.e("WebSocket", "Failed to decode message: ${e.message}")
        }

    }

    fun sendPingRequest() {
        viewModelScope.launch {
            val wsMessage = WsMessage(
                type = WsMessageType.IM_ONLINE.value,
                data = loggedInUser!!.id
            )
            val messageJson = Json.encodeToJsonElement(wsMessage).toString()
            webSocketClient.sendMessage2(messageJson)
        }
    }

    fun saveUser(user: User) {
        userRepository.saveUser(user)
        loggedUser = user
        loggedInUser = user
    }


}