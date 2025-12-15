package com.commu.mobile.data.repository.call

import com.commu.mobile.model.Call
import com.commu.mobile.model.network.AgoraTokenRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface CallRepository {
    val calls: Flow<List<Call>>
    val agoraToken: StateFlow<AgoraTokenRequest?>
    suspend fun saveAgoraToken(token: AgoraTokenRequest)
    suspend fun broadcastCallStatusUpdate(call: Call, userToBeNotifiedId: String)
    suspend fun endCall(call: Call, sendToBackend: Boolean = true)
    suspend fun requestCall(call: Call): Result<Unit>
    suspend fun getCall(callerId: String): Flow<Call?>
    suspend fun saveCallLocally(call: Call): Any
    suspend fun updateCallStatus(callId:String, callStatus: String)

}