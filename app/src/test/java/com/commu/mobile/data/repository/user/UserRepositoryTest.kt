package com.commu.mobile.data.repository.user

import com.commu.mobile.data.datastore.UserStore
import com.commu.mobile.data.db.dao.UserDao
import com.commu.mobile.data.network.UserApi
import com.commu.mobile.model.User
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.ArrayList

class UserRepositoryTest {

    private val userStore: UserStore = mockk(relaxed = true)
    private val userApi: UserApi = mockk(relaxed = true)
    private val userDao: UserDao = mockk(relaxed = true)
    private val userRepository = UserRepositoryImpl(userStore, userApi, userDao)

    @Test
    fun `syncFriends fetches friends from api and saves to dao if different`() = runTest {
        val userId = "user1"
        val remoteFriends = listOf(User(id = "friend1", name = "Friend 1", phoneNumber = "123456789", createdAt = "now"))
        
        // Mocking local friends to be empty initially
        coEvery { userDao.getFriends() } returns flowOf(emptyList()) 
        coEvery { userApi.getFriends(userId) } returns ArrayList(remoteFriends)

        userRepository.syncFriends(userId)

        coVerify { userApi.getFriends(userId) }
        coVerify { userDao.saveFriends(ArrayList(remoteFriends)) }
    }
    
    @Test
    fun `saveUser saves to userStore`() = runTest {
        val user = User(id = "user1", name = "User 1", phoneNumber = "123456789", createdAt = "now")
        
        userRepository.saveUser(user)
        
        coVerify { userStore.saveUser(any()) }
    }
}
