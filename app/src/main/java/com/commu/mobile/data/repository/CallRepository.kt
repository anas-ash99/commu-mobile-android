package com.commu.mobile.data.repository

import android.util.Log
import com.commu.mobile.data.db.CallDao
import com.commu.mobile.data.network.CallApi
import com.commu.mobile.model.Call
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CallRepository @Inject constructor(
    private val callDao: CallDao,
    private val callApi: CallApi
) {

    suspend fun createCall(call: Call): Result<Call> {
        try {
            val newCall = callApi.createCall(call)
            withContext(Dispatchers.IO) {
                callDao.saveCall(newCall)
            }
            return Result.success(newCall)
        }catch (e:Exception){
            Log.e("creating call", e.message, e)
            return Result.failure(e)
        }

    }

    fun getCallLocally(callId:String):Flow<Call?>{
        return callDao.getCall(callId)
    }
}