package com.commu.mobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.commu.mobile.data.enums.AppScreen
import com.commu.mobile.data.enums.UiEvent
import com.commu.mobile.data.enums.UiEvent.*
import com.commu.mobile.data.repository.call.CallRepository
import com.commu.mobile.data.repository.chat.ChatRepository
import com.commu.mobile.data.repository.chat.MessageRepository
import com.commu.mobile.data.repository.user.UserRepository
import com.commu.mobile.model.Chat
import com.commu.mobile.model.Message
import com.commu.mobile.model.User
import com.commu.mobile.model.ui.Quadruple
import com.commu.mobile.presentation.events.HomeScreenEvents
import com.commu.mobile.presentation.state.HomeState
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
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val messageRepository: MessageRepository,
    private val userRepository: UserRepository,
    private val callRepository: CallRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()
    var isInitiated = false

    init {
        collectChatFlows()
        collectCallFlows()
    }

    private fun collectCallFlows() {
        viewModelScope.launch {
            callRepository.calls.collect { calls ->
                _state.update { state ->
                    state.copy(
                        calls = calls
                    )
                }
            }

        }
    }

    private fun collectChatFlows() {
        combine(
            chatRepository.chats,
            userRepository.loggedInUser,
            userRepository.friends,
            messageRepository.getLastMessages()
        ) { chats, loggedInUser, friends, lastMessages ->

            Quadruple(chats, loggedInUser, friends, lastMessages)
        }.onEach { (chats, loggedInUser, friends, lastMessages) ->


            val chats = combineChats(chats, friends, lastMessages)
            val sortedChats = chats.sortedByDescending { chat -> chat.lastMessage?.createdAt }
            _state.update { currentState ->
                currentState.copy(
                    chats = sortedChats,
                    loggedInUser = loggedInUser,
                    friends = friends,
                    isScreenLoading = false
                )
            }
            if (!isInitiated && loggedInUser != null) {
                syncFriends()
                syncChats()
                syncMessages()
                isInitiated = true
            }
        }.launchIn(viewModelScope)
    }

    private fun combineChats(
        chats: List<Chat>,
        users: List<User>,
        messages: List<Message>
    ): List<Chat> {
        return chats.map { chat ->
            chat.copy(
                lastMessage = messages.firstOrNull { it.chatId == chat.id } ?: Message(),
                otherUser = users.firstOrNull { chat.users.contains(it.id) } ?: User()
            )
        }
    }

    private fun syncFriends() {
        viewModelScope.launch {
            userRepository.syncFriends(_state.value.loggedInUser!!.id)
        }
    }

    private fun syncMessages() {
        viewModelScope.launch {
            messageRepository.syncMessages(_state.value.loggedInUser!!.id)
        }
    }


    fun onEvent(event: HomeScreenEvents) {
        when (event) {
            is HomeScreenEvents.SearchChats -> {}

            HomeScreenEvents.OnSearchClick -> {

            }

            is HomeScreenEvents.RequestDialog -> {
                _state.update { body ->
                    body.copy(
                        isUserListDialogShown = event.request
                    )
                }
            }

            HomeScreenEvents.OnPlusButtonClick -> {
                _state.update { body ->
                    body.copy(
                        isUserListDialogShown = true
                    )
                }
            }

            is HomeScreenEvents.OnChatItemClick -> {
                val screen = "${AppScreen.CHAT_SCREEN}/${event.userId}/${event.chatId}"
                sendUiEvent(Navigation(screen))
            }

            is HomeScreenEvents.OnUserSelection -> {
                val chatId: String = _state.value.chats.firstOrNull {
                    it.users.contains(event.userId) && it.users.contains(_state.value.loggedInUser!!.id)
                }?.id ?: UUID.randomUUID().toString()
                val screen = "${AppScreen.CHAT_SCREEN}/${event.userId}/$chatId"
                sendUiEvent(Navigation(screen))
            }

            is HomeScreenEvents.OnCallItemClick -> {}
        }
    }


    private fun sendUiEvent(event: UiEvent) {
        viewModelScope.launch {
            _uiEvent.send(event)
        }
    }

    private fun syncChats() {
        viewModelScope.launch {
            chatRepository.syncChats(_state.value.loggedInUser!!.id)
        }
    }
}
