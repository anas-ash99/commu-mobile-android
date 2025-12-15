package com.commu.mobile.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.commu.mobile.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users")
    fun getFriends(): Flow<List<User>>

    @Upsert
    suspend fun saveUser(user: User)

    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUser(userId: String): Flow<User?>

    @Upsert
    suspend fun saveFriends(users: List<User>)

    @Query("UPDATE users SET isOnline = :status WHERE id = :userId")
    suspend fun updateUserStatus(userId: String, status: Boolean)
}