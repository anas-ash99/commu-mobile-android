package com.commu.mobile.data.repository.user

import android.util.Log
import com.commu.mobile.data.data_store.UserStore
import com.commu.mobile.data.db.dao.UserDao
import com.commu.mobile.data.network.UserApi
import com.commu.mobile.model.User
import com.commu.mobile.model.network.AgoraTokenRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userStore: UserStore,
    private val userApi: UserApi,
    private val userDao: UserDao
): UserRepository {

    override val loggedInUser = userStore.getUserFlow
    override val friends: Flow<List<User>> = userDao.getFriends()

    override fun getUser(userId:String): Flow<User?> {
        return userDao.getUser(userId)
    }

    override suspend fun setOnlineStatus(userId:String, status: Boolean){
        userDao.updateUserStatus(userId, status)
    }
    override fun getAllUsers(): Flow<List<User>> = flow {
        try {
            val users = userApi.getAllUsers()
            emit(users)
        } catch (e: Exception) {
            Log.e("fetching all users", e.message, e)
            emit(arrayListOf())
        }
    }

    override suspend fun updateFriendLocally(user: User){
        try {
            userDao.saveUser(user)
        }catch (e:Exception){
            Log.e("updating friend", e.message, e)
        }
    }
     override suspend fun syncFriends(userId: String) {
        try {
            val remoteFriends = userApi.getFriends(userId)
            if(friends != remoteFriends){
                userDao.saveFriends(remoteFriends)
            }
        }catch (e:Exception){
            Log.e("getting friends", e.message, e)
        }
    }
    override suspend fun saveUser(user: User){
        val userJson = Json.encodeToString(user)
        userStore.saveUser(userJson)
    }

    override suspend fun logout(){
        userStore.clearUser()
    }

    override suspend fun syncFcmToken(token:String) {
        try {
            loggedInUser.first()?.let { user ->
                println("syncing token")

                val body = mapOf("userId" to user.id, "token" to token)
                userApi.updateToken(body)
            }
        }catch (e: Exception){
            Log.e("syncing fcm token", e.message, e)
        }
    }

}