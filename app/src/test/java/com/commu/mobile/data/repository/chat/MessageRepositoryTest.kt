package com.commu.mobile.data.repository.chat

import com.commu.mobile.data.db.dao.ChatDao
import com.commu.mobile.data.db.dao.MessageDao
import com.commu.mobile.data.network.MessageApi
import com.commu.mobile.model.Message
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.ArrayList

class MessageRepositoryTest {

    private val messageApi: MessageApi = mockk(relaxed = true)
    private val messageDao: MessageDao = mockk(relaxed = true)
    private val chatDao: ChatDao = mockk(relaxed = true)
    private val messageRepository = MessageRepoImpl(messageApi, messageDao, chatDao)

    @Test
    fun `syncMessages fetches messages from api and saves to dao`() = runTest {
        val user = "user1"
        val messages = listOf(
            Message(id = "msg1", chatId = "chat1", authorUserId = "user1", content = "Hello", createdAt = "1000")
        )

        coEvery { messageApi.getMessagesForUser(user) } returns ArrayList(messages)

        messageRepository.syncMessages(user)

        coVerify { messageApi.getMessagesForUser(user) }
        coVerify { messageDao.clearMessages() }
        coVerify { messageDao.saveMessages(ArrayList(messages)) }
    }

    @Test
    fun `sendMessage calls api and dao`() = runTest {
        val message = Message(id = "msg1", chatId = "chat1", authorUserId = "user1", content = "Hello", createdAt = "1000")

        messageRepository.sendMessage(message)

        coVerify { messageApi.sendMessage(message) }
        coVerify { messageDao.saveMessage(message) }
    }
}
