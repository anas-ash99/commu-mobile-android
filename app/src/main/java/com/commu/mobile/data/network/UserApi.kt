package com.commu.mobile.data.network

import com.commu.mobile.model.User
import com.commu.mobile.model.network.AgoraTokenRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface UserApi {
    @GET("/users/")
    suspend fun getAllUsers(): List<User>

    @GET("/users/{userId}/friends")
    suspend fun getFriends(@Path("userId") userId: String): ArrayList<User>

    @PUT("/users/fcm-token")
    suspend fun updateToken(@Body request: Map<String, String>)
}