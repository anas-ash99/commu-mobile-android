package com.commu.mobile.presentation.ui.home_screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.commu.mobile.model.User

@Composable
fun UsersDialog(
    onUserClick: (User) -> Unit,
    onDismiss: () -> Unit,
    users: List<User>
) {
    Dialog(
        onDismissRequest = onDismiss,
        content = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(10.dp)
                    )
                    .background(Color.White)
            ) {
                Spacer(Modifier.height(20.dp))
                Text(
                    "Please choose a user to chat with:",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp),
                    fontSize = 18.sp
                )
                users.onEach {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUserClick(it)
                                onDismiss()
                            }
                            .padding(10.dp)
                    ) {
                        Text(it.name)
                    }
                }

            }
        }

    )
}