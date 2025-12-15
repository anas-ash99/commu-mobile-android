package com.commu.mobile.data.repository.chat

import android.util.Log
import com.commu.mobile.data.db.dao.ChatDao
import com.commu.mobile.data.network.ChatApi
import com.commu.mobile.model.Chat
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ChatRepoImpl @Inject constructor(
    private val chatApi: ChatApi,
    private val chatDao: ChatDao
) : ChatRepository {

    override val chats = chatDao.findAllChats()



    override suspend fun syncChats(userId: String) {
        try {
            val remoteChats = chatApi.getChatsForUser(userId)
            chatDao.clearChats()
            chatDao.saveChats(remoteChats)
        } catch (e: Exception) {
            Log.e("syncing chats", e.message, e)
        }
    }

    override fun getChat(id: String): Flow<Chat> {
        return chatDao.findChat(id)
    }

    override suspend fun saveChat(chat: Chat) {
        try {
            chatDao.saveChat(chat)
            chatApi.saveChat(chat)
        } catch (e: Exception) {
            Log.e("saving chat", e.message, e)
        }
    }

    override suspend fun saveChatLocally(chat: Chat) {
        try {
            chatDao.saveChat(chat)
        } catch (e: Exception) {
            Log.e("saving chat locally", e.message, e)
        }
    }

    override suspend fun getChatByUserId(userId: String): Chat? {
        return chatDao.getChatByUserId(userId)
    }

}