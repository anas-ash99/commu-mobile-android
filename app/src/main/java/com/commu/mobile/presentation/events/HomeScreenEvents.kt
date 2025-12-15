package com.commu.mobile.presentation.events

sealed interface HomeScreenEvents {
    data class SearchChats(val text:String): HomeScreenEvents
    data class OnUserSelection(val userId: String): HomeScreenEvents
    data object OnSearchClick: HomeScreenEvents
    data class OnChatItemClick(val chatId:String, val userId: String): HomeScreenEvents
    data class OnCallItemClick(val callId:String): HomeScreenEvents
    data object OnPlusButtonClick :HomeScreenEvents
    data class RequestDialog(val request: Boolean): HomeScreenEvents
}