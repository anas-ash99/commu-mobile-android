package com.commu.mobile.model.network

data class AcceptCallBody(
    val callId:String,
    val channelName:String,
    val callerId:String
)
