package com.commu.mobile.presentation.ui.chat_screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.commu.mobile.R
import com.commu.mobile.presentation.events.ChatScreenEvents
import com.commu.mobile.presentation.ui.color.AppColor

@Composable
fun MessageTextField(message:TextFieldValue, trailingIcon:Int, onAction: (ChatScreenEvents) -> Unit) {
    TextField(
        value = message,
        onValueChange = { onAction(ChatScreenEvents.TypeMessage(it)) },
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .fillMaxWidth()
            .background(Color(0xFFf2f3f5)),
        colors = TextFieldDefaults.colors(
            unfocusedTextColor = Color.Transparent,
            focusedContainerColor = Color.Transparent,
            cursorColor = AppColor,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ) ,
        placeholder = {
            Text("Type here", color = Color(0xFFa7a8b3))
        },
        maxLines = 10,
        trailingIcon = {
            IconButton(onClick = {
                onAction(ChatScreenEvents.OnSendClick)
            }) {
                Icon(
                    painter = painterResource(trailingIcon),
                    modifier = Modifier.size(24.dp),
                    contentDescription = "mic"
                )
            }
        },
        textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
    )
}

@Preview(showBackground = true)
@Composable
fun MessageTextFieldPreview() {
    MessageTextField(
        message = TextFieldValue("Hello"),
        trailingIcon = R.drawable.mic2,
        onAction = {}
    )
}