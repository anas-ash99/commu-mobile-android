package com.commu.mobile.model

import kotlinx.serialization.Serializable


@Serializable
data class Notification(
    val id: String,
    val userId: String,
    val title: String,
    val body: String,
    val type: String,
    val isRead: Boolean,
    val data: String? = null,  // nullable like Go's *string
    val createdAt: String
)