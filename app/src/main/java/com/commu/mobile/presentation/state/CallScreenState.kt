package com.commu.mobile.presentation.state

import com.commu.mobile.model.Call
import com.commu.mobile.model.User

data class CallScreenState (
    val call: Call = Call(),
    val otherUser: User = User(),
    val isInPipMode: Boolean= false,
    val loggedInUser: User = User(),
    val isScreenLoading: Boolean = true,
    val isOnSpeaker: Boolean = false,
    val isMuted: Boolean = false,
)