package com.commu.mobile.presentation.ui.home_screen.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.automirrored.filled.PhoneMissed
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.commu.mobile.R
import com.commu.mobile.model.Call
import com.commu.mobile.model.CallStatus
import com.commu.mobile.presentation.ui.color.AppColor
import com.commu.mobile.utils.getTimeForCallItem
import java.time.Instant


@Composable
fun CallItem(
    modifier: Modifier = Modifier,
    call: Call,
    loggedInUserId: String,
    onCallClick: () -> Unit
) {

    val isIncomingPhone = call.callerId == loggedInUserId

    Button(
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.Black
        ),
        shape = RectangleShape,
        contentPadding = PaddingValues(0.dp),
        onClick = onCallClick
    ) {
        Row(
            modifier = modifier
                .padding(10.dp)
                .height(55.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.blank_profile_picture),
                contentDescription = "Circular Image",
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop // Crop the image to fit
            )
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                val name =
                    if (isIncomingPhone) call.receiverName else call.callerName
                val icon: Pair<Color, ImageVector> = when {

                    call.status == CallStatus.ENDED.raw && isIncomingPhone -> Pair(
                        Color.Green,
                        Icons.AutoMirrored.Filled.CallMade
                    )
                    call.status == CallStatus.ENDED.raw && !isIncomingPhone -> Pair(
                        Color.Green,
                        Icons.AutoMirrored.Filled.CallReceived
                    )
                    call.status == CallStatus.MISSED.raw -> Pair(
                        Color.Red,
                        Icons.AutoMirrored.Filled.PhoneMissed
                    )

                    else -> Pair(Color.Green, Icons.AutoMirrored.Filled.CallMade)
                }

                Text(name, fontWeight = FontWeight.W500, fontSize = 18.sp)
                Spacer(Modifier.height(2.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        icon.second,
                        contentDescription = null,
                        tint = icon.first,
                        modifier = modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        call.createdAt.getTimeForCallItem(),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            Spacer(Modifier.width(5.dp))
            IconButton({}) {
                Icon(Icons.Default.Phone, contentDescription = null, tint = AppColor)
            }

        }
    }
}


@Preview
@Composable
private fun CallItemPreview() {
    CallItem(
        modifier = Modifier.background(Color.White),
        call = Call(
            receiverName = "Anas Ashraf",
            callerId = "user1",
            status = CallStatus.ENDED.raw,
            createdAt = Instant.now().minusSeconds(60 * 60 * 24 * 20).toString()
        ),
        loggedInUserId = "user1"
    ) { }
}