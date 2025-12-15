package com.commu.mobile.data.repository.chat

import android.util.Log
import com.commu.mobile.data.db.dao.ChatDao
import com.commu.mobile.data.db.dao.MessageDao
import com.commu.mobile.data.network.MessageApi
import com.commu.mobile.data.repository.chat.MessageRepository
import com.commu.mobile.model.Chat
import com.commu.mobile.model.Message
import kotlinx.coroutines.flow.Flow
import java.net.ConnectException
import javax.inject.Inject

class MessageRepoImpl @Inject constructor(
    private val messageApi: MessageApi,
    private val messageDao: MessageDao,
    private val chatDao: ChatDao
) : MessageRepository {

    override fun getMessageForChat(chatId: String): Flow<List<Message>> {
        return messageDao.findMessagesByChat(chatId)
    }

    override suspend fun syncMessages(user: String){
        try {
            val messages = messageApi.getMessagesForUser(user)
            messageDao.clearMessages()
            messageDao.saveMessages(messages)
        } catch (e: KotlinNullPointerException) {
            Log.e("fetching messages for user", e.message, e)
            messageDao.saveMessages(arrayListOf())
        } catch (e: Exception) {
            Log.e("fetching messages for user", e.message, e)
        }
    }

    override suspend fun sendMessage(message: Message) {
        try {
            messageApi.sendMessage(message)
            messageDao.saveMessage(message)
        }catch (e: ConnectException){
            messageDao.saveMessage(message)
            Log.e("sending message",e.message, e)
        }
        catch (e: Exception) {
            Log.e("sending message",e.message, e)
        }
    }

    override suspend fun saveMessage(message: Message) {
        if (chatDao.chatExists(message.chatId)){
            chatDao.saveChat(
                Chat(
                    id = message.chatId,
                    users = listOf(message.authorUserId, message.otherUserId),
                    createdAt = message.createdAt,
                )
            )
        }
        messageDao.saveMessage(message)
    }

    override fun getLastMessages(): Flow<List<Message>> {
       return messageDao.getLastMessages()
    }

}