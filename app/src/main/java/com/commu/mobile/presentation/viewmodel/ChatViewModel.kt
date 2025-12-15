package com.commu.mobile.presentation.viewmodel

import android.Manifest
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.commu.mobile.R
import com.commu.mobile.data.enums.AppScreen
import com.commu.mobile.data.enums.UiEvent
import com.commu.mobile.data.repository.chat.ChatRepository
import com.commu.mobile.data.repository.chat.MessageRepository
import com.commu.mobile.data.repository.user.UserRepository
import com.commu.mobile.model.Call
import com.commu.mobile.model.Chat
import com.commu.mobile.model.Message
import com.commu.mobile.model.ui.Quadruple
import com.commu.mobile.presentation.events.ChatScreenEvents
import com.commu.mobile.presentation.state.ChatScreenState
import com.commu.mobile.utils.TimeUtils
import com.commu.mobile.utils.getDateForChat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val messageRepository: MessageRepository,
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(ChatScreenState())
    val state = _state.asStateFlow()

    private var chatId = savedStateHandle["chatId"] ?: ""
    private val otherUserId = savedStateHandle["otherUserId"] ?: ""

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private var job: Job? = null

    init {
        collectFlows()
    }

    private fun collectFlows() {
        combine(
            userRepository.loggedInUser,
            userRepository.getUser(otherUserId),
            chatRepository.getChat(chatId),
            messageRepository.getMessageForChat(chatId)
        ) { loggedInUser, otherUser, chat, messages ->
            Quadruple(loggedInUser, otherUser, chat, messages)
        }.onEach { data ->
            _state.update { state ->
                state.copy(
                    loggedInUser = data.first,
                    otherUser = data.second,
                    chat = data.third ?: state.chat,
                    messages = data.fourth,
                    isScreenLoading = false
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onEvent(event: ChatScreenEvents) {
        when (event) {
            is ChatScreenEvents.TypeMessage ->
                _state.update {
                    it.copy(
                        messageContent = event.text,
                        trailingIcon = if (event.text.text.trim()
                                .isBlank()
                        ) R.drawable.mic2 else R.drawable.send3
                    )
                }

            ChatScreenEvents.OnMicClick -> {}
            is ChatScreenEvents.OnSendClick ->
                sendMessage()

            is ChatScreenEvents.OnMessageSeen ->
                markMessagesAsRead(event.message)

            ChatScreenEvents.OnUserHeaderClick -> {}
            is ChatScreenEvents.OnScroll ->
                handelOnScroll(event.firstVisibleMessage)

            ChatScreenEvents.OnStopScrolling ->
                if (_state.value.messages.size > 1) startJob()

            ChatScreenEvents.OnCallButtonClick ->
                sendUiEvent(UiEvent.RequestPermission(Manifest.permission.RECORD_AUDIO))

            ChatScreenEvents.OnAudioPermissionGranted ->
                navigateToCallScreen()
        }
    }

    private fun sendMessage() {

        if (state.value.messageContent.text.trim().isNotBlank()) {
            viewModelScope.launch {
                // if first message, save the chat
                if (_state.value.messages.isEmpty()) {
                    createNewChat()
                }
            }
            val msg = Message(
                id = UUID.randomUUID().toString(),
                authorUserId = _state.value.loggedInUser!!.id,
                otherUserId = _state.value.otherUser!!.id,
                authorName = _state.value.loggedInUser!!.name,
                chatId = chatId,
                content = state.value.messageContent.text.trim(),
                createdAt = Instant.now().toString()
            )
            viewModelScope.launch {
                messageRepository.sendMessage(msg)
                _state.update { body ->
                    body.copy(
                        messageContent = TextFieldValue("")
                    )
                }
            }

        }


    }

    private suspend fun createNewChat() {
        val chat = Chat(
            id = chatId,
            users = listOf(_state.value.loggedInUser!!.id, _state.value.otherUser!!.id),
            createdAt = Instant.now().toString()
        )
        chatRepository.saveChat(chat)
        _state.value = state.value.copy(
            chat = chat
        )
    }

    private fun markMessagesAsRead(message: Message) {
        if (message.seenAt == null && message.authorUserId != _state.value.loggedInUser!!.id) {
            message.seenAt = TimeUtils.formatCurrentDateTime()
            viewModelScope.launch {
                messageRepository.sendMessage(message)
            }

        }
    }

    private fun navigateToCallScreen() {

        sendUiEvent(
            UiEvent.NavigateToCallActivity(
                UUID.randomUUID().toString(),
                state.value.otherUser?.name ?: "",
                state.value.otherUser?.id ?: ""
            )
        )

    }

    private fun handelOnScroll(firstVisibleMessage: Int) {
        if (_state.value.messages.size > 1) {
            val date = _state.value.messages[firstVisibleMessage].createdAt.getDateForChat()
            _state.update {
                it.copy(isDateLabelVisible = true, dateLabelText = date)
            }
            cancelJob()
        }
    }

    private fun sendUiEvent(event: UiEvent) {
        viewModelScope.launch {
            _uiEvent.send(event)
        }
    }

    private fun startJob() {
        if (job?.isActive == true) {
            return
        }
        job = viewModelScope.launch {
            if (isActive) { // Ensure the coroutine wasn't canceled
                delay(3000)
                _state.update { body ->
                    body.copy(
                        isDateLabelVisible = false
                    )
                }

            }
        }
    }

    private fun cancelJob() {
        job?.cancel()
    }

}