package com.commu.mobile.data.enums

enum class WsMessageType(val value: String) {
    UPDATE_USER("update_user"),
    REQUEST_CALL("request_call"),
    UPDATE_CALL_STATUS("update_call_status"),
    CALL_RESPONSE("call_response"),
    CHAT_MESSAGE("chat_message"),
    STATUS_CHANGE("status_change"),
    AGORA_TOKEN("agora_token");

    companion object {
        fun fromValue(value: String): WsMessageType? {
            return entries.firstOrNull { it.value == value }
        }
    }
}