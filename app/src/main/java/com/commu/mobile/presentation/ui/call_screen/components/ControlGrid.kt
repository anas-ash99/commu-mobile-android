package com.commu.mobile.presentation.ui.call_screen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.commu.mobile.model.CallType
import com.commu.mobile.model.ui.Quadruple
import com.commu.mobile.presentation.state.CallScreenState

@Composable
fun ControlGrid(
    state: CallScreenState,
    onMicClick:()-> Unit,
    onVideoClick:()-> Unit,
    onSpeakerClick:()-> Unit,
) {
    // 2 Rows of 3 buttons
    val controls = listOf(
        Quadruple(Icons.Rounded.MicOff, "Mute", state.isMuted, onMicClick),
        Quadruple(Icons.Rounded.Videocam, "Video", state.call.type == CallType.VIDEO.raw, onVideoClick),
        Quadruple(Icons.AutoMirrored.Rounded.VolumeUp, "Speaker", state.isOnSpeaker, onSpeakerClick),
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        // Split list into chunks of 3 for rows
        controls.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                rowItems.forEach { (icon, label, isActive, onClick) ->
                    ControlIcon(icon, label, isActive, onClick = onClick)
                }
            }
        }
    }
}