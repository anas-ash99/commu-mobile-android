package com.commu.mobile.data.network

import com.commu.mobile.model.Message
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface MessageApi {

    @GET("/chats/message?key=userId")
    suspend fun getMessagesForUser(@Query("value") userId: String): ArrayList<Message>

    @GET("/chats/message?key=chatId")
    suspend fun getMessagesForChat(@Query("value") chatId: String): ArrayList<Message>

    @POST("/chats/message")
    suspend fun sendMessage(@Body message: Message)
}