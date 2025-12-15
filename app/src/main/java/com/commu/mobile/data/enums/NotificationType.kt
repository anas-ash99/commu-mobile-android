package com.commu.mobile.data.enums

enum class NotificationType(val type: String) {
    MESSAGE("chat_message"),
    CALL("request_call"),
    UPDATE_STATUS("update_call_status");
    companion object {
        fun fromString(type: String): NotificationType? {
            return NotificationType.entries.find { it.type == type }
        }
    }
}