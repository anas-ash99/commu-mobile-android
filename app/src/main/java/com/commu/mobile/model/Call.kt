package com.commu.mobile.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.commu.mobile.model.network.AgoraTokenRequest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class CallType(val raw: String) {
    @SerialName("audio")
    AUDIO("audio"),

    @SerialName("video")
    VIDEO("video");

    companion object {
        fun String.equals(callType: CallType): Boolean{
            return callType.name == this
        }
        fun fromString(value: String): CallType? =
            entries.firstOrNull { it.raw == value }
    }
}

@Serializable
enum class CallStatus(val raw: String) {

    RINGING("ringing"),

    PENDING("pending"),
    Connected("in_progress"),

    ENDED("ended"),
    CANCELED("canceled"),

    MISSED("missed"),
    NO_ANSWER("no_answer"),

    DECLINED("declined");

    companion object {
        fun fromString(value: String): CallStatus? =
            entries.firstOrNull { it.raw == value }
    }
}

@Serializable
@Entity(tableName = "calls")
data class Call(
    @PrimaryKey
    val id: String = "",
    val type: String = CallType.AUDIO.raw,
    val status: String = CallStatus.PENDING.raw,
    val callerId: String = "",
    val receiverId: String = "",
    val callerName: String = "",
    val receiverName: String = "",
    val channelName: String = "",
    val startedAt: String? = null,
    val endedAt: String? = null,
    val duration: Int? = null,
    val createdAt:String = ""
)

@Serializable
data class CallResponse(
    val callId:String,
    val isAccepted: Boolean,
    val callerId:String,
    val channelName:String
)

@Serializable
data class EndCallRequest(
    val callId:String,
    val endedAt: String,
    val startedAt: String
)


@Serializable
data class UpdateCallStatusRequest(
    val callId:String,
    val userId: String,
    val status: String
)
@Serializable
data class CallWithToken(
    val call: Call,
    val tokenRequest: AgoraTokenRequest
)

