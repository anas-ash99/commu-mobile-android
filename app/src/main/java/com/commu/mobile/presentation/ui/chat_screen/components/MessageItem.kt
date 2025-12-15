package com.commu.mobile.presentation.ui.chat_screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.commu.mobile.model.Message
import com.commu.mobile.presentation.events.ChatScreenEvents
import com.commu.mobile.ui.theme.AppColor
import com.commu.mobile.utils.TimeUtils
import com.commu.mobile.utils.getDayTime

@Composable
fun MessageItem(
    message: Message,
    loggedUserId: String,
    onAction: (ChatScreenEvents) -> Unit
) {
    LaunchedEffect(Unit) {
        if (message.seenAt == null) {
            onAction(ChatScreenEvents.OnMessageSeen(message))
        }
    }

    val isCurrentUser = message.authorUserId == loggedUserId
    val bubbleColor = if (isCurrentUser) AppColor else Color.White
    val textColor = if (isCurrentUser) Color.White else Color.Black


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp, horizontal = 8.dp) // Little breathing room
        ) {
            val alignment = if (isCurrentUser) Alignment.CenterEnd else Alignment.CenterStart
                Row(
                    modifier = Modifier
                        .align(alignment)
                        .widthIn(max = 320.dp) // Prevents bubble from stretching too wide
                        .clip(
                            RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isCurrentUser) 16.dp else 4.dp, // Tail effect left
                                bottomEnd = if (isCurrentUser) 4.dp else 16.dp    // Tail effect right
                            )
                        )
                        .background(bubbleColor)
                        .clickable { },
                    verticalAlignment = Alignment.Bottom,
                )
                {
                    Spacer(Modifier.width(12.dp))

                    Text(
                        text = message.content,
                        fontSize = 15.sp,
                        color = textColor,
                        modifier = Modifier
                            .padding(top = 10.dp, bottom = 10.dp)
                            .weight(1f, fill = false)
                    )

                    Spacer(Modifier.width(8.dp))

                    // Time and Status Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 6.dp, end = 8.dp)
                    ) {
                        Text(
                            text = message.createdAt.getDayTime(),
                            fontSize = 11.sp,
                            // Make time slightly lighter than the main text
                            color = textColor.copy(alpha = 0.7f)
                        )
                        if (isCurrentUser) {
                            MessageStatus(message)
                        }
                    }

                }

            }



}



@Preview(showBackground = true)
@Composable
fun MessageItemPreview() {
    MessageItem(
        message = Message(content = "Hello, World!", createdAt = TimeUtils.formatCurrentDateTime(), authorUserId = "1"),
        loggedUserId = "1",
        onAction = {},
    )
}