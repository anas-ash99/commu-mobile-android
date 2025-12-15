package com.commu.mobile.data.enums

import android.R
import com.commu.mobile.model.Call

sealed class UiEvent {
    data class Navigation(val route: String): UiEvent()
    data class NavigateToCallActivity(val callId: String, val otherUserName:String, val otherUserId: String): UiEvent()
    data class RequestPermission(val permission: String): UiEvent()
    data class ToastMessage(val message: String): UiEvent()
    data object BackClick: UiEvent()

}