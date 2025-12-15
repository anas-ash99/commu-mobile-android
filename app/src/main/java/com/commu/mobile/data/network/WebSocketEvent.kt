package com.commu.mobile.data.network

import com.commu.mobile.model.Call
import com.commu.mobile.model.CallWithToken
import com.commu.mobile.model.Message
import com.commu.mobile.model.User
import com.commu.mobile.model.network.AgoraTokenRequest

sealed class WebSocketEvent {

    data class NewChatMessage(val msg: Message) : WebSocketEvent()
    data class UpdateUser(val user: User) : WebSocketEvent()
    data class NewCallResponse(val isAccepted: Boolean, val callId: String) : WebSocketEvent()
    data class NewAgoraToken(val token: AgoraTokenRequest) : WebSocketEvent()
    data class UpdateCallStatus(val callId:String, val callStatus:String) : WebSocketEvent()
    data class NewCallRequest(val callWithToken: CallWithToken) : WebSocketEvent()
    data class OnlineStatusChange(val isOnline: Boolean, val userID: String) : WebSocketEvent()
}