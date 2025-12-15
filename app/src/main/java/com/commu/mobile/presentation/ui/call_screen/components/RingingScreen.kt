package com.commu.mobile.presentation.ui.call_screen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.commu.mobile.model.Call
import com.commu.mobile.presentation.ui.shared.ProfileAvatarPlaceholder

@Composable
fun RingingScreen(
    call: Call,
    text: String,
    onDecline: () -> Unit,
    onAccept: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top: Caller Info
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(60.dp))
            ProfileAvatarPlaceholder()
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = call.callerName,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.7f)
            )
        }

        // Bottom: Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Accept Button
            CallActionButton(
                icon = Icons.Rounded.Call,
                backgroundColor = Color(0xFF34C759),
                contentDescription = "Accept",
                onClick = onAccept,
                size = 72.dp
            )
            // Decline Button
            CallActionButton(
                icon = Icons.Rounded.CallEnd,
                backgroundColor = Color(0xFFFF3B30), // iOS Red
                contentDescription = "Decline",
                onClick = onDecline,
                size = 72.dp
            )

        }
    }
}