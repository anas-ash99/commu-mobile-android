package com.commu.mobile.data.repository.user

import com.commu.mobile.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface UserRepository {
    val loggedInUser: Flow<User?>
    val friends: Flow<List<User>>
    fun getUser(userId:String): Flow<User?>
    suspend fun setOnlineStatus(userId:String, status: Boolean)
    fun getAllUsers(): Flow<List<User>>
    suspend fun updateFriendLocally(user: User)
    suspend fun syncFriends(userId: String)
    suspend fun saveUser(user: User)

    suspend fun logout()
    suspend fun syncFcmToken(token:String)

}