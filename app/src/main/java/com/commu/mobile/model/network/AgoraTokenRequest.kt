package com.commu.mobile.model.network

import kotlinx.serialization.Serializable

@Serializable
data class AgoraTokenRequest(
    val channelName:String,
    val token: String
)
