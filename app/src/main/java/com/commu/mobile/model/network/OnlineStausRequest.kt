package com.commu.mobile.model.network

import kotlinx.serialization.Serializable

@Serializable
data class OnlineStausRequest(
    val userId: String,
    val status: Boolean
)
