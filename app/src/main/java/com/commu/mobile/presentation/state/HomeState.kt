package com.commu.mobile.presentation.state

import com.commu.mobile.model.Call
import com.commu.mobile.model.Message
import com.commu.mobile.model.Chat
import com.commu.mobile.model.User

data class HomeState(
    var chats: List<Chat> = emptyList(),
    var calls: List<Call> = emptyList(),
    var lastMessages: List<Message> = emptyList(),
    var friends: List<User> = emptyList(),
    val loggedInUser: User? = null,
    val isScreenLoading: Boolean = true,
    val uiTrigger: Int = 0,
    val isUserListDialogShown:Boolean = false,
    val isReceivingCallUiShown:Boolean = false,
    val navigationState:String = ""
)
