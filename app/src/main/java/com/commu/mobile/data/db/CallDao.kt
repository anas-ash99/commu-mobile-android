package com.commu.mobile.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.commu.mobile.model.Call
import kotlinx.coroutines.flow.Flow

@Dao
interface CallDao {

    @Insert
    fun saveCall(call: Call)

    @Query("SELECT * FROM calls")
    fun getAllCalls():Flow<List<Call>>

}