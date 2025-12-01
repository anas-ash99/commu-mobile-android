package com.commu.mobile.data.network

import android.util.Log
import com.commu.mobile.data.Constants.HOST
import com.commu.mobile.data.db.Data.loggedInUser
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.sendSerialized
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import io.ktor.websocket.send
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

class WebSocketClient {

    private val websocketBaseUrl = "ws://$HOST/ws"
    private var webSocket: WebSocket? = null
    private val _messages = MutableSharedFlow<String>()
    val messages = _messages.asSharedFlow()
    private var session: DefaultClientWebSocketSession? = null


    // 1. Initialize the Client (The "Engine")
    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .pingInterval(30, TimeUnit.SECONDS) // KEEPS CONNECTION ALIVE: Sends a ping every 30s
            .connectTimeout(10, TimeUnit.SECONDS) // Time to wait for initial connection
            .readTimeout(0, TimeUnit.MILLISECONDS) // 0 means no timeout (crucial for WebSockets!)
            .build()
    }

    // 2. Initialize the Request (The "Address")
    // Replace with your actual server IP and port



    suspend fun sendMessage(message: String) {
        if (session != null) {
            session?.send(message)
            Log.i("Websocket", "Message sent")
        } else {
            Log.e("Websocket", "Cannot send message, session is not active.")
        }
    }

    fun connect(clientId:String, onMessageReceived: (String) -> Unit) {
        val url = "$websocketBaseUrl?clientID=${clientId}-android"
        val request: Request = Request.Builder().url(url).build()

        if (webSocket != null) return // Already connected
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.i("Websocket", "Websocket connection successfully established")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
//                println("text $text")
                onMessageReceived(text)
            }
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e("Websocket", "Websocket connection lost")
                this@WebSocketClient.webSocket = null
            }
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                this@WebSocketClient.webSocket = null
            }
        })
    }

    fun sendMessage2(text: String): Boolean {
        // 1. Check if socket exists
//        if (webSocket == null) {
//            // Attempt to reconnect immediately
//            connect()
//            return false // Tell UI to queue the message or show "Connecting..."
//        }

        // 2. Try sending
        val success = webSocket?.send(text) == true

        // 3. If send failed (returns false), the socket is likely dead
//        if (!success) {
//            webSocket = null
//            connect() // Trigger reconnection
//        }

        return success
    }

}
