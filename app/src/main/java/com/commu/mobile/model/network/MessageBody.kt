package com.commu.mobile.model.network

import com.google.gson.annotations.SerializedName

data class MessageBody(
    @SerializedName("to_clients")
    var toClients:List<String> = listOf(),
    var data:String = ""
)