package com.commu.mobile.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.commu.mobile.model.Call
import com.commu.mobile.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface CallDao {

    @Upsert
    fun saveCall(call: Call)

    @Query("SELECT * FROM calls WHERE id = :callId")
    fun getCall(callId: String): Flow<Call?>

    @Query("SELECT * FROM calls")
    fun getAllCalls():Flow<List<Call>>

}