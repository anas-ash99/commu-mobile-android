package com.commu.mobile.presentaion.events

sealed interface CallScreenEvents {
    data object OnCallAccept: CallScreenEvents
    data object OnCallDecline: CallScreenEvents
}