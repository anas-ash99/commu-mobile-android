package com.commu.mobile.data.enums

enum class WsMessageType(val value: String) {
    UPDATE_USER("update_user"),
    REQUEST_CALL("request_call"),
    CREATE_CALL("create_call"),
    IM_ONLINE("im_online"),
    CHAT_MESSAGE("chat_message"),
    USER_GOES_OFFLINE("user_goes_offline");

    companion object {
        fun fromValue(value: String): WsMessageType? {
            return entries.firstOrNull { it.value == value }
        }
    }
}