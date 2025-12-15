package com.commu.mobile.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.commu.mobile.model.Call
import kotlinx.coroutines.flow.Flow

@Dao
interface CallDao {

    @Upsert
    suspend fun saveCall(call: Call)

    @Query("SELECT * FROM calls WHERE id = :callId")
    fun getCall(callId: String): Flow<Call?>

    @Query("SELECT * FROM calls")
    fun getAllCalls(): Flow<List<Call>>

    @Query("UPDATE calls SET status = :callStatus WHERE id = :callId")
    suspend fun updateCallStatus(callId: String, callStatus: String)

}