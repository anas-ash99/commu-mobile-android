package com.commu.mobile.utils

import android.icu.util.TimeZone
import android.util.Log
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale


fun String.getTimeForChatItem(): String {
    return try {
        val instant = Instant.parse(this)

        val parsedDateTime = instant.atZone(ZoneId.systemDefault())
        val now = ZonedDateTime.now()

        // Same day?
        if (parsedDateTime.toLocalDate() == now.toLocalDate()) {

            val minutes = ChronoUnit.MINUTES.between(parsedDateTime, now).toInt()
            val hours = ChronoUnit.HOURS.between(parsedDateTime, now).toInt()

            return when {
                minutes < 1 -> "now"
                hours < 1   -> "${minutes}m"
                else        -> "${hours}h"
            }
        }

        if (parsedDateTime.toLocalDate() == now.minusDays(1).toLocalDate()) {
            return "Yesterday"
        }

        parsedDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yy"))

    } catch (e: Exception) {
        ""
    }
}


fun String.getLocalDate(): String{
    val instant = Instant.parse(this)

    // Convert to local timezone
    val dateTime = instant.atZone(ZoneId.systemDefault())
    return dateTime.toLocalDate().toString()
}
fun String.getDateForChat(): String {
    return try {
        // Parse ISO-8601 UTC timestamp
        val instant = Instant.parse(this)
        val now = LocalDateTime.now()
        val sevenDaysAgo = now.minusDays(7)

        val localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())

        if (localDateTime.toLocalDate() == LocalDate.now()) {
            return "Today"
        }

        if (isYesterday(localDateTime)){
            return "Yesterday"
        }
        if (localDateTime.isAfter(sevenDaysAgo) && localDateTime.isBefore(now.plusNanos(1))){
            return localDateTime.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        }
        // Format: "December 08, 2025"
        val outputFormatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy")
        localDateTime.format(outputFormatter)

    } catch (e: Exception) {
        Log.e("ChatDateParser", e.message ?: "Unknown error", e)
        ""
    }
}

fun isYesterday(dateTime: LocalDateTime): Boolean {
    val yesterday = LocalDate.now().minusDays(1)
    val startOfYesterday = yesterday.atStartOfDay()       // 00:00:00
    val endOfYesterday = yesterday.atTime(LocalTime.MAX)  // 23:59:59.999999999

    return !dateTime.isBefore(startOfYesterday) && !dateTime.isAfter(endOfYesterday)
}


fun String.getDayTime(): String {

    try {
        val instant = Instant.parse(this)
        // 2️⃣ Convert to user's local timezone
        val parsedDateTime = instant.atZone(ZoneId.systemDefault())

        val outputFormatter = DateTimeFormatter.ofPattern("HH:mm")
        val formattedDate = parsedDateTime.format(outputFormatter)
        return formattedDate
    }catch (e:Exception){
        Log.e("DayTimeParser", e.message ?: "Unknown error", e)
        return ""
    }
}

fun String.encode(): String {
    return URLEncoder.encode(this, StandardCharsets.UTF_8.toString())
}

fun String.decodeUrl(): String {
    return URLDecoder.decode(this, StandardCharsets.UTF_8.toString())
}


fun String.getTimeForCallItem(): String{
    val instant = Instant.parse(this)
    val dateTime = instant.atZone(ZoneId.systemDefault())

    val now = ZonedDateTime.now(ZoneId.systemDefault())

    val today = now.toLocalDate()
    val targetDate = dateTime.toLocalDate()

    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val dayTimeFormatter = DateTimeFormatter.ofPattern("EEEE 'at' HH:mm", Locale.ENGLISH)
    val fullFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' HH:mm", Locale.ENGLISH)

    return when {
        // Today
        targetDate == today -> {
            dateTime.format(timeFormatter)
        }

        // Within last 7 days
        !targetDate.isAfter(today) &&
                targetDate.isAfter(today.minusDays(7)) -> {
            dateTime.format(dayTimeFormatter)
        }

        // Older than 7 days
        else -> {
            dateTime.format(fullFormatter)
        }
    }
}


