package com.commu.mobile.presentaion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.commu.mobile.data.db.Data.loggedInUser
import com.commu.mobile.data.repository.AgoraRepository
import com.commu.mobile.data.repository.ChatRepository
import com.commu.mobile.data.repository.MessageRepository
import com.commu.mobile.data.repository.UserRepository
import com.commu.mobile.model.Chat
import com.commu.mobile.model.Message
import com.commu.mobile.model.User
import com.commu.mobile.presentaion.events.HomeScreenEvents
import com.commu.mobile.presentaion.state.HomeState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val messageRepository: MessageRepository,
    private val userRepository: UserRepository,
    private val agoraRepository: AgoraRepository
) : ViewModel() {

    val state = MutableStateFlow(HomeState())
    val friends: Flow<List<User>> = userRepository.friends
    val chats: Flow<List<Chat>> = chatRepository.getChats()
    val lastMessages: Flow<List<Message>> = messageRepository.getLastMessages()
    init {
        syncFriends()
        syncChats()
        syncMessages()
        handleWebsocket()
    }

    private fun syncFriends() {
        viewModelScope.launch {
            userRepository.syncFriends(loggedInUser!!.id)
        }
    }

    private fun syncMessages() {
        viewModelScope.launch {
            messageRepository.syncMessages(loggedInUser!!.id)
        }
    }

    fun resetNavigation() {
        state.update { body ->
            body.copy(
                navigationState = ""
            )
        }
    }


    private fun handleWebsocket() {

//        webSocketClient.connect(loggedInUser!!.id){
//            println(it)
//        }
//
//        viewModelScope.launch {
//            webSocketClient.messages.collect {
//                val message = Json.decodeFromString<WsMessage>(it)
//                when(WsMessageType.fromValue(message.type)){
//                    WsMessageType.UPDATE_USER -> {
//                        val user = Json.decodeFromString<User>(message.data)
//                        userRepository.updateFriendLocally(user)
//                    }
//                    WsMessageType.CHAT_MESSAGE -> {
//                        val chatMessage = Json.decodeFromString<Message>(message.data)
//                        if (chats.first()
//                                .indexOfFirst { chat -> chat.id == chatMessage.chatId } == -1
//                        ) {
//                            createNewChat(chatMessage)
//                        }
//                        messageRepository.saveMessage(chatMessage)
//                    }
//                    WsMessageType.CREATE_CALL ->{
//                        val call = Json.decodeFromString<Call>(message.data)
//                        if (call.receiverId == loggedInUser!!.id && call.status == "calling") {
////                        state.update { body ->
////                            body.copy(
////                                isReceivingCallUiShown = true
////                            )
////                        }
//                            state.update { body ->
//                                body.copy(
//                                    navigationState = AppScreen.CALL_SCREEN.name + "/" + call.id
//                                )
//                            }
//                        }
//                    }
//                    WsMessageType.IM_ONLINE -> {
//                        println("${message.data} is now online")
//                        userRepository.setOnlineStatus(message.data, true)
//                    }
//                    WsMessageType.USER_GOES_OFFLINE -> {
//                        println("${message.data} is now offline")
//
//                        userRepository.setOnlineStatus(message.data, false)
//                    }
//                    WsMessageType.REQUEST_CALL -> {}
//                    null -> {}
//                }
//            }
//        }
    }

    private fun createNewChat(message: Message) {
        val chat = Chat(
            id = message.chatId,
            users = listOf(loggedInUser!!.id, message.authorUserId)
        )
        viewModelScope.launch {
            chatRepository.saveChatLocally(chat)
        }
    }

    fun onEvent(event: HomeScreenEvents) {
        when (event) {
            is HomeScreenEvents.SearchChats -> {

            }

            HomeScreenEvents.OnSearchClick -> {

            }

            is HomeScreenEvents.RequestDialog -> {
                state.update { body ->
                    body.copy(
                        isUserListDialogShown = event.request
                    )
                }
            }

            HomeScreenEvents.OnPlusButtonClick -> {
                state.update { body ->
                    body.copy(
                        isUserListDialogShown = true
                    )
                }
            }

            HomeScreenEvents.OnChatItemClick -> {

            }

            HomeScreenEvents.OnDismissCall -> {
                state.update { body ->
                    body.copy(
                        isReceivingCallUiShown = false
                    )
                }
            }

            HomeScreenEvents.OnAcceptCall -> {
                agoraRepository.joinChannel("test_channel")
            }
        }
    }


    private fun syncChats() {
        viewModelScope.launch {
            chatRepository.syncChats(loggedInUser!!.id)
        }
    }
}






























