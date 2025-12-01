package com.commu.mobile.presentaion.state

data class CallScreenState (
    val isOngoingCallUiShown:Boolean = false,
    val callStatus:String = "calling",
    val shouldNavigateBack: Boolean = false
)