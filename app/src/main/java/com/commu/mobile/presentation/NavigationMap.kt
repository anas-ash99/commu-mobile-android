package com.commu.mobile.presentation

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import com.commu.mobile.presentation.ui.chat_screen.ChatScreen
import com.commu.mobile.presentation.ui.home_screen.HomeScreen
import com.commu.mobile.presentation.ui.login_screen.LoginScreen
import com.commu.mobile.presentation.viewmodel.AppViewModel
import com.commu.mobile.data.enums.AppScreen
import com.commu.mobile.data.enums.UiEvent
import com.commu.mobile.model.Call
import com.commu.mobile.presentation.ui.ObserveAsEvents
import com.commu.mobile.utils.encode


@Composable
fun NavigationMap() {
    val navController = rememberNavController()
    val appViewModel: AppViewModel = hiltViewModel()
    val state by appViewModel.state.collectAsState()
    val context = LocalContext.current
    BingPoller(
        onResume = { appViewModel.connectWs() },
        sendBingRequest = { appViewModel.ping() }
    )

    ObserveAsEvents(appViewModel.uiEvent) { event ->
        when (event) {
            is UiEvent.NavigateToCallActivity -> {

                val fullScreenIntent = Intent(context, CallActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("callId", event.callId)
                    putExtra("otherUserId", event.otherUserId)
                    putExtra("otherUserName", event.otherUserName)
                }
                context.startActivity(fullScreenIntent)
            }

            else -> {}
        }
    }

    if (!state.isUserLoading) {
        val startScreen = when {
            state.loggedInUser == null -> AppScreen.LOGIN_SCREEN.name
            else -> AppScreen.HOME_SCREEN.name
        }
        NavHost(
            navController = navController,
            startDestination = startScreen
        )
        {
            composable(
                route = AppScreen.HOME_SCREEN.name
            ) {
                HomeScreen(navController)
            }
            composable(
                route = AppScreen.LOGIN_SCREEN.name
            ) {
                LoginScreen(navController, state.allUsers, appViewModel::saveUser)
            }

            composable(
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern =
                            "myapp://navigation/${AppScreen.CHAT_SCREEN.name}/{otherUserId}/{chatId}"
                    }
                ),
                route = AppScreen.CHAT_SCREEN.name + "/{otherUserId}/{chatId}",
            ) {
                ChatScreen(navController)
            }

        }

    }


}


