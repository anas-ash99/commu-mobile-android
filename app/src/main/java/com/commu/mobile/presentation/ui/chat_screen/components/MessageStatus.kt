package com.commu.mobile.presentation.ui.chat_screen.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.commu.mobile.model.Message
import com.commu.mobile.presentation.ui.color.ReadIndoctrinator

@Composable
fun MessageStatus(message: Message) {
    Spacer(Modifier.width(4.dp))

    val (icon, tint ) = when{
        message.deliveredAt == null -> Pair(Icons.Default.AccessTime, ReadIndoctrinator)
        message.seenAt == null -> Pair(Icons.Default.Check, ReadIndoctrinator)
        else -> Pair(Icons.Default.DoneAll, ReadIndoctrinator)
    }

    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(15.dp)
    )

}