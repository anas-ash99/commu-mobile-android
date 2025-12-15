package com.commu.mobile.data.repository.chat

import com.commu.mobile.model.Chat
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun syncChats(userId: String)
    val chats: Flow<List<Chat>>
    fun getChat(id: String): Flow<Chat?>
    suspend fun saveChat(chat: Chat)
    suspend fun saveChatLocally(chat: Chat)
    suspend fun getChatByUserId(userId: String): Chat?
}