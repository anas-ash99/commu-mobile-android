package com.commu.mobile.presentation.ui.chat_screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.commu.mobile.presentation.events.ChatScreenEvents
import com.commu.mobile.presentation.state.ChatScreenState
import com.commu.mobile.presentation.ui.color.AppColor

@Composable
fun ChatBottomBar(state: ChatScreenState, onAction: (ChatScreenEvents) -> Unit){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button (
                onClick = {  },
                modifier = Modifier
                    .size(50.dp),
                shape = CircleShape,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = AppColor,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "add", Modifier.size(30.dp))
            }
            Spacer(Modifier.width(10.dp))
            MessageTextField(state.messageContent, state.trailingIcon, onAction)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChatBottomBarPreview() {
    ChatBottomBar(
        state = ChatScreenState(),
        onAction = {}
    )
}