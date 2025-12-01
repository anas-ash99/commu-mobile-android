package com.commu.mobile.model

import kotlinx.serialization.Serializable


@Serializable
data class OnlineMessage(
    val userId:String = "",
    val time:String = ""
)
