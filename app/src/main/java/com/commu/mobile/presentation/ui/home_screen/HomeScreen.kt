package com.commu.mobile.presentation.ui.home_screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.commu.mobile.data.enums.UiEvent
import com.commu.mobile.presentation.events.HomeScreenEvents
import com.commu.mobile.presentation.ui.shared.ObserveAsEvents
import com.commu.mobile.presentation.ui.home_screen.components.CallList
import com.commu.mobile.presentation.ui.home_screen.components.ChatList
import com.commu.mobile.presentation.ui.home_screen.components.Header
import com.commu.mobile.presentation.ui.home_screen.components.MainTabs
import com.commu.mobile.presentation.ui.home_screen.components.UsersDialog
import com.commu.mobile.presentation.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    navController: NavController,
) {
    val homeViewModel: HomeViewModel = hiltViewModel()
    val state by homeViewModel.state.collectAsState()
    val pagerState = rememberPagerState(initialPage = 0) { 2 }
    val coroutineScope = rememberCoroutineScope()
    ObserveAsEvents(homeViewModel.uiEvent) { event ->
        when(event){
            is UiEvent.Navigation -> navController.navigate(route = event.route)
            else -> {}
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.size(60.dp),
                onClick = { homeViewModel.onEvent(HomeScreenEvents.RequestDialog(true)) },
                shape = CircleShape,
                containerColor = Color(0xFF009688),
                contentColor = Color.White
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = "Check Action",
                    Modifier.size(30.dp)
                )
            }
        }
    )
    { innerPadding ->
        if (!state.isScreenLoading)  {
            Text(state.uiTrigger.toString(), Modifier.size(0.dp))
            Column(
                Modifier.padding(innerPadding)
            ) {
                Header(homeViewModel::onEvent)
                MainTabs(pagerState.currentPage){
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(it)
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when(page){
                        0 -> {
                            ChatList(
                                chats = state.chats,
                                loggedInUserId = state.loggedInUser!!.id,
                                onEvent = homeViewModel::onEvent
                            )
                        }
                        1 -> CallList(
                            calls = state.calls,
                            loggerIdUserId = state.loggedInUser!!.id,
                            onEvents = homeViewModel::onEvent
                        )
                    }
                }
                if (state.isUserListDialogShown) {
                    UsersDialog(
                        users = state.friends,
                        onDismiss = {
                            homeViewModel.onEvent(HomeScreenEvents.RequestDialog(false))
                        },
                        onUserClick = { user ->
                            homeViewModel.onEvent(HomeScreenEvents.OnUserSelection(user.id))

                        }
                    )
                }
            }


        }

    }
}


