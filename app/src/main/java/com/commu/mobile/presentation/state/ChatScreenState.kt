package com.commu.mobile.presentation.state

import androidx.compose.ui.text.input.TextFieldValue
import com.commu.mobile.R
import com.commu.mobile.model.Chat
import com.commu.mobile.model.Message
import com.commu.mobile.model.User

data class ChatScreenState(
    val chat: Chat? = null,
    val messages: List<Message> = emptyList(),
    val loggedInUser: User? = null,
    val otherUser: User? = null,
    val chatId:String = "",
    val isScreenLoading: Boolean = true,
    val scrollPosition:Int = 0,
    val messageContent:TextFieldValue = TextFieldValue(""),
    val trailingIcon:Int = R.drawable.mic2,
    val uiTrigger:Int = 0,
    val isDateLabelVisible:Boolean = false,
    val dateLabelText:String = "",
    val navigationScreen:String = ""
)
