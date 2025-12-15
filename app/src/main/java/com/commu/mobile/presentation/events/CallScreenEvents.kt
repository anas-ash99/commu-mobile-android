package com.commu.mobile.presentation.events

sealed interface CallScreenEvents {
    data class OnAudioPermissionResults(val granted: Boolean) : CallScreenEvents
    data object OnCallAccept: CallScreenEvents
    data object OnCallDecline: CallScreenEvents
    data object OnEndCallClick: CallScreenEvents
    data object OnBackPress: CallScreenEvents
    data object OnMuteClick: CallScreenEvents
    data object OnVideoClick: CallScreenEvents
    data object OnSpeakerClick: CallScreenEvents
    data object RequestAudioPermission: CallScreenEvents
}