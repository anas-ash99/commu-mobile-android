package com.commu.mobile.utils

import android.os.Build
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

object TimeUtils {
    fun formatCurrentDateTime(): String {
        val currentDateTime = ZonedDateTime.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z z")
        return currentDateTime.format(formatter)
    }
}
