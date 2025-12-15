package com.commu.mobile.presentation.ui.chat_screen.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.commu.mobile.R
import com.commu.mobile.model.User
import com.commu.mobile.presentation.events.ChatScreenEvents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatAppTopBar(user: User, onAction: (ChatScreenEvents) -> Unit, navController: NavController) {

    TopAppBar(
        title = {
            Row(
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onAction(ChatScreenEvents.OnUserHeaderClick)
                    }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.blank_profile_picture),
                    contentDescription = "Circular Image",
                    modifier = Modifier
                        .size(45.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(12.dp))
                Column (
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start,
                ){
                    Text(user.name, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    AnimatedVisibility(visible = user.isOnline) {
                        Text("Online", fontSize = 15.sp, color = Color(0XFF40d160))
                    }
                }
            }

        },
        navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Search")
            }
        },

        actions = {
            IconButton(onClick = {
                onAction(ChatScreenEvents.OnCallButtonClick)
            }) {
                Icon(painter = painterResource(id = R.drawable.phone), contentDescription = "phone", Modifier.size(30.dp))
            }
        }
    )

}

@Preview(showBackground = true)
@Composable
fun ChatAppTopBarPreview() {
    ChatAppTopBar(
        user = User(name = "Anas Ashraf", isOnline = true),
        onAction = {},
        navController = rememberNavController()
    )
}