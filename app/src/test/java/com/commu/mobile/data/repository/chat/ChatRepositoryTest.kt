package com.commu.mobile.data.repository.chat

import com.commu.mobile.data.db.dao.ChatDao
import com.commu.mobile.data.network.ChatApi
import com.commu.mobile.model.Chat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ChatRepositoryTest {

    private val chatApi: ChatApi = mockk(relaxed = true)
    private val chatDao: ChatDao = mockk(relaxed = true)
    private val chatRepository = ChatRepoImpl(chatApi, chatDao)

    @Test
    fun `syncChats fetches chats from api and saves to dao`() = runTest {
        val userId = "user1"
        val chats = listOf(Chat(id = "chat1", users = listOf("user1", "user2"), createdAt = "1000"))

        coEvery { chatApi.getChatsForUser(userId) } returns ArrayList(chats)

        chatRepository.syncChats(userId)

        coVerify { chatApi.getChatsForUser(userId) }
        coVerify { chatDao.clearChats() }
        coVerify { chatDao.saveChats(ArrayList(chats)) }
    }

    @Test
    fun `saveChat calls api and dao`() = runTest {
        val chat = Chat(id = "chat1", users = listOf("user1", "user2"), createdAt = "1000")

        chatRepository.saveChat(chat)

        coVerify { chatDao.saveChat(chat) }
        coVerify { chatApi.saveChat(chat) }
    }

    @Test
    fun `saveChatLocally calls dao only`() = runTest {
        val chat = Chat(id = "chat1", users = listOf("user1", "user2"), createdAt = "1000")

        chatRepository.saveChatLocally(chat)

        coVerify { chatDao.saveChat(chat) }
        coVerify(exactly = 0) { chatApi.saveChat(chat) }
    }
}
