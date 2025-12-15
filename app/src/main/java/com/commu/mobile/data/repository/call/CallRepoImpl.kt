package com.commu.mobile.data.repository.call

import android.util.Log
import com.commu.mobile.data.db.dao.CallDao
import com.commu.mobile.data.network.CallApi
import com.commu.mobile.model.Call
import com.commu.mobile.model.EndCallRequest
import com.commu.mobile.model.UpdateCallStatusRequest
import com.commu.mobile.model.network.AgoraTokenRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CallRepoImpl @Inject constructor(
    private val callDao: CallDao,
    private val callApi: CallApi
): CallRepository {

    override val calls = callDao.getAllCalls()
    private var _agoraToken = MutableStateFlow<AgoraTokenRequest?>(null)
    override val agoraToken = _agoraToken.asStateFlow()

    override suspend fun saveAgoraToken(token: AgoraTokenRequest) {
        _agoraToken.value = token
    }

    override suspend fun broadcastCallStatusUpdate(call: Call, userToBeNotifiedId: String) {
        try {

            val request = UpdateCallStatusRequest(
                call.id,
                userToBeNotifiedId,
                call.status
            )
            callDao.saveCall(call)
            callApi.declineCall(request)
        }catch (e: Exception){
            Log.e("RequestCall", e.message, e)
        }
    }
    override suspend fun endCall(call: Call, sendToBackend: Boolean) {
        try {
            val body = EndCallRequest(call.id, call.endedAt!!, call.startedAt!!)
            callDao.saveCall(call)
            if (sendToBackend){
                callApi.endCall(body)
            }
        }catch (e: Exception){
            Log.e("RequestCall", e.message, e)
        }
    }


    override suspend fun requestCall(call: Call): Result<Unit> {
        try {
            val newCall = callApi.createCall(call)
            saveCallLocally(newCall.call)
            _agoraToken.value = newCall.tokenRequest
            return Result.success(Unit)
        }catch (e:Exception){
            Log.e("RequestCall", e.message, e)
            return Result.failure(e)
        }

    }

    override suspend fun getCall(callerId: String): Flow<Call?> {
        return callDao.getCall(callerId)
    }

    override suspend fun saveCallLocally(call: Call) = withContext(Dispatchers.IO) {
        try {
            callDao.saveCall(call)
        }catch (e: Exception){
            Log.e("SaveCallLocally", e.message, e)
        }
    }


    override suspend fun updateCallStatus(callId: String, callStatus: String) {
        try {
            callDao.updateCallStatus(callId, callStatus)
        }catch (e: Exception){
            Log.e("UpdateCallStatus", e.message, e)
        }
    }

}
