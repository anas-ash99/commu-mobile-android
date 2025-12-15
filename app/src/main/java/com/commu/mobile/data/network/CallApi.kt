package com.commu.mobile.data.network

import com.commu.mobile.model.Call
import com.commu.mobile.model.CallWithToken
import com.commu.mobile.model.EndCallRequest
import com.commu.mobile.model.UpdateCallStatusRequest
import retrofit2.http.Body
import retrofit2.http.PATCH
import retrofit2.http.POST

interface CallApi {
    @POST("/calls/")
    suspend fun createCall(@Body call:Call): CallWithToken
    @PATCH("/calls/end-call")
    suspend fun endCall(@Body request: EndCallRequest)
    @PATCH("/calls/status")
    suspend fun declineCall(@Body request: UpdateCallStatusRequest)


}