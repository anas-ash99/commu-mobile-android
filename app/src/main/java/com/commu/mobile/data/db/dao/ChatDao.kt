package com.commu.mobile.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.commu.mobile.model.Chat
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    @Query("SELECT * FROM chats")
    fun findAllChats(): Flow<List<Chat>>

    @Query("SELECT * FROM chats WHERE id = :chatId")
    fun findChat(chatId: String): Flow<Chat>

    @Query("SELECT EXISTS(SELECT * FROM chats WHERE id = :chatId)")
    suspend fun chatExists(chatId: String): Boolean

    @Upsert
    suspend fun saveChat(chat: Chat)

    @Upsert
    suspend fun saveChats(chats: List<Chat>)

    @Query("DELETE FROM chats")
    suspend fun clearChats()

    @Query("DELETE FROM chats WHERE id = :chatId")
    suspend fun deleteById(chatId: String)

    @Query("SELECT * FROM chats WHERE :userId IN (users) AND LENGTH(users) = 2")
    suspend fun getChatByUserId(userId: String): Chat?
}