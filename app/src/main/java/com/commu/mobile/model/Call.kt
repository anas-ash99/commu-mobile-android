package com.commu.mobile.model

import androidx.room.Entity
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "calls")
data class Call(
    var id :String = "",
    var callerId:String = "",
    var receiverId:String = "",
    var createdAt:String = "",
    var isVoice:Boolean = true,
    var chatName:String = "",
    var status:String =""
)
