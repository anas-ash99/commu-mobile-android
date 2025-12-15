package com.commu.mobile.presentation.ui.call_screen.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.commu.mobile.presentation.events.CallScreenEvents
import com.commu.mobile.presentation.state.CallScreenState
import com.commu.mobile.presentation.ui.shared.ProfileAvatarPlaceholder

@Composable
fun ConnectedScreen(
    state: CallScreenState,
    text:String,
    onEvent: (CallScreenEvents) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Slightly smaller avatar for connected state
        ProfileAvatarPlaceholder(size = 100.dp)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = state.otherUser.name,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        // Grid of Controls (Mute, Speaker, etc.)
        ControlGrid(
            state,
            onMicClick = {onEvent(CallScreenEvents.OnMuteClick)},
            onVideoClick = { onEvent(CallScreenEvents.OnVideoClick) },
            onSpeakerClick = {onEvent(CallScreenEvents.OnSpeakerClick)},
        )

        Spacer(modifier = Modifier.height(32.dp))

        // End Call Button
        CallActionButton(
            icon = Icons.Rounded.CallEnd,
            backgroundColor = Color(0xFFFF3B30),
            contentDescription = "End Call",
            onClick = {onEvent(CallScreenEvents.OnEndCallClick)},
            size = 72.dp
        )

        Spacer(modifier = Modifier.height(40.dp))
    }
}