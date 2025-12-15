package com.commu.mobile.model.network

import kotlinx.serialization.Serializable

@Serializable
data class WsMessage(
    var type:String = "",
    var data:String = ""
)