package com.commu.mobile.data.network

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.commu.mobile.data.Constants.HOST
import com.commu.mobile.data.enums.WsMessageType
import com.commu.mobile.data.network.WebSocketEvent.*
import com.commu.mobile.model.Call
import com.commu.mobile.model.CallResponse
import com.commu.mobile.model.CallWithToken
import com.commu.mobile.model.Message
import com.commu.mobile.model.User
import com.commu.mobile.model.WsMessage
import com.commu.mobile.model.network.AgoraTokenRequest
import com.commu.mobile.model.network.OnlineStausRequest
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class WebSocketClient @Inject constructor (
    private val client: OkHttpClient
){

    var clientId: String = ""

    private var webSocket: WebSocket? = null
    private val _event = MutableSharedFlow<WebSocketEvent>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val event = _event.asSharedFlow()

    fun connect() {
        val url = "ws://$HOST/ws/connect?clientID=${clientId}"
        val request: Request = Request.Builder().url(url).build()
        if (webSocket != null) return // Already connected
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.i("Websocket", "Websocket connection successfully established")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                println("new ws message $text")
                handelIncomingMessages(text)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e("Websocket", "Websocket connection lost: ${t.message}")
                this@WebSocketClient.webSocket = null
                // wait for 3 seconds and try to reconnect
                Handler(Looper.getMainLooper()).postDelayed({
                    connect()
                }, 3000) // 3 seconds
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                this@WebSocketClient.webSocket = null
            }
        })
    }


    private fun handelIncomingMessages(msg: String) {
        println("web socket new message $msg")
        val message = Json.decodeFromString<WsMessage>(msg)
        when (WsMessageType.fromValue(message.type)) {
            WsMessageType.UPDATE_USER -> {
                val user = Json.decodeFromString<User>(message.data)
                _event.tryEmit(UpdateUser(user))
            }

            WsMessageType.STATUS_CHANGE -> {
                val statusRequest = Json.decodeFromString<OnlineStausRequest>(message.data)
                _event.tryEmit(
                    OnlineStatusChange(
                        statusRequest.status,
                        statusRequest.userId
                    )
                )
            }

            WsMessageType.CHAT_MESSAGE -> {
                val message: Message = Json.decodeFromString(message.data)
                _event.tryEmit(NewChatMessage(message))

            }

            WsMessageType.CALL_RESPONSE -> {
                val callResponse: CallResponse = Json.decodeFromString(message.data)
                _event.tryEmit(
                    NewCallResponse(
                        callResponse.isAccepted,
                        callResponse.callId
                    )
                )

            }
            WsMessageType.REQUEST_CALL -> {
                val callWithToken: CallWithToken = Json.decodeFromString(message.data)
                _event.tryEmit(NewCallRequest(callWithToken))
            }

            WsMessageType.AGORA_TOKEN -> {
                val agoraToken = Json.decodeFromString<AgoraTokenRequest>(message.data)
                _event.tryEmit(NewAgoraToken(agoraToken))
            }
            WsMessageType.UPDATE_CALL_STATUS -> {
                val map: Map<String, String> = Json.decodeFromString(message.data)
                _event.tryEmit(UpdateCallStatus(map["call_id"]!!, map["call_status"]!!))
            }
            null -> {}
        }

    }

    fun sendMessage(text: String): Boolean {
        // 1. Check if socket exists
        if (webSocket == null) {
            connect()
            return false
        }

        val success = webSocket?.send(text) == true

        // 3. If send failed (returns false), the socket is likely dead
        if (!success) {
            webSocket = null
            connect()
        }

        return success
    }

}
