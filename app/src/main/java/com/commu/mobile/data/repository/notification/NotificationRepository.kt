package com.commu.mobile.data.repository.notification

import javax.inject.Singleton


interface NotificationRepository {
    suspend fun onReceiveNotification(title: String, message: String, screenName: String)
}