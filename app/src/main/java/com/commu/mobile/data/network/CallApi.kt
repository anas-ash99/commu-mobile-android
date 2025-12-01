package com.commu.mobile.data.network

import com.commu.mobile.model.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface CallApi {
    @POST("/call")
    suspend fun createCall(@Body call:Call): Call
}