package com.commu.mobile.presentaion.ui.call_screen

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.commu.mobile.R
import com.commu.mobile.presentaion.events.CallScreenEvents
import com.commu.mobile.presentaion.viewmodel.CallViewModel
import com.commu.mobile.presentaion.viewmodel.HomeViewModel

@Composable
fun CallScreen(navController: NavController){

    val homeViewModel: CallViewModel = hiltViewModel()
    val state by homeViewModel.state.collectAsState()
    val user by homeViewModel.user.collectAsState()
    val context = LocalContext.current
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    LaunchedEffect(state.callStatus) {
        if (state.callStatus == "calling"){
            mediaPlayer?.release()
            mediaPlayer = playSound(context)
        } else if (state.callStatus == "talking") {
            stopSound(mediaPlayer)
        }
    }

    // Trigger navigation when shouldNavigateBack is true
    LaunchedEffect(state.shouldNavigateBack) {
        if (state.shouldNavigateBack) {
            stopSound(mediaPlayer)
            navController.popBackStack()
        }
    }
    Column (
        modifier = Modifier.fillMaxSize().background(Color.White).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column (
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Spacer(Modifier.height(30.dp))
            if (!state.isOngoingCallUiShown){
                Text("Incoming audio call ...")
            }
            Spacer(Modifier.height(15.dp))
            user?.let {
                Text((it.name), fontSize = 20.sp, fontWeight = FontWeight.Medium)
            } ?: Text("")
        }
        Image(
            painter = painterResource(id = R.drawable.blank_profile_picture),
            contentDescription = "Circular Image",
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )

        if (!state.isOngoingCallUiShown){
            Row (
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 50.dp)
                    .padding(bottom = 40.dp)
            ) {
                IconButton( onClick = {
                    homeViewModel.onEvent(CallScreenEvents.OnCallDecline)
                },
                    Modifier
                        .clip(CircleShape)
                        .background(Color.Red)
                        .padding(5.dp)
                ) {
                    Icon(
                        Icons.Filled.Phone,
                        contentDescription = "Check Action",
                        Modifier.size(35.dp),
                        tint = Color.White
                    )
                }

                IconButton( onClick = {
                    homeViewModel.onEvent(CallScreenEvents.OnCallAccept)
                },
                    Modifier
                        .clip(CircleShape)
                        .background(Color.Green)
                        .padding(5.dp)

                ) {
                    Icon(
                        Icons.Filled.Phone,
                        contentDescription = "Check Action",
                        Modifier.size(35.dp),
                        tint = Color.White
                    )
                }
            }

        }else{
            Row (
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 25.dp, vertical = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Gray)
                    .padding(12.dp)
            ){
                IconButton( onClick = {
                },
                    Modifier
                        .clip(CircleShape)
                        .background(Color.DarkGray)
                ) {
                    Icon(
                        Icons.Filled.MoreHoriz,
                        contentDescription = "Check Action",
                        Modifier.size(25.dp),
                        tint = Color.White
                    )
                }

                IconButton( onClick = {
                },
                    Modifier
                        .clip(CircleShape)
                        .background(Color.DarkGray)

                ) {
                    Icon(
                        Icons.Filled.Videocam,
                        contentDescription = "Check Action",
                        Modifier.size(25.dp),
                        tint = Color.White
                    )
                }


                IconButton( onClick = {
                },
                    Modifier
                        .clip(CircleShape)
                        .background(Color.DarkGray)

                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Check Action",
                        Modifier.size(25.dp),
                        tint = Color.White
                    )
                }
                IconButton( onClick = {
                },
                    Modifier
                        .clip(CircleShape)
                        .background(Color.DarkGray)
                ) {
                    Icon(
                        Icons.Filled.MicOff,
                        contentDescription = "Check Action",
                        Modifier.size(25.dp),
                        tint = Color.White
                    )
                }
                IconButton( onClick = {
                },
                    Modifier
                        .clip(CircleShape)
                        .background(Color.Red)

                ) {
                    Icon(
                        Icons.Filled.Phone,
                        contentDescription = "Check Action",
                        Modifier.size(25.dp),
                        tint = Color.White
                    )
                }
            }
        }

    }


}

fun playSound(context: Context): MediaPlayer? {
    val newPlayer = MediaPlayer.create(context, R.raw.whatsapp_incoming_call)
    newPlayer?.start()
    return newPlayer
}
fun stopSound(mediaPlayer: MediaPlayer?) {
    mediaPlayer?.let {
        if (it.isPlaying) {
            it.stop()
        }
        it.release()
    }
}
