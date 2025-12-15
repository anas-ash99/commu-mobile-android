package com.commu.mobile.presentation.ui.chat_screen

import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.commu.mobile.presentation.events.ChatScreenEvents
import com.commu.mobile.presentation.ui.chat_screen.components.ChatAppTopBar
import com.commu.mobile.presentation.ui.chat_screen.components.ChatBottomBar
import com.commu.mobile.presentation.ui.chat_screen.components.ChatList
import com.commu.mobile.presentation.ui.chat_screen.components.DateLabel
import com.commu.mobile.presentation.viewmodel.ChatViewModel
import com.commu.mobile.data.enums.UiEvent
import com.commu.mobile.presentation.CallActivity
import com.commu.mobile.presentation.ui.ObserveAsEvents
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatScreen(
    navController: NavController,
) {
    val viewModel = hiltViewModel<ChatViewModel>()
    val state by viewModel.state.collectAsState()

    val context = LocalContext.current
    val listState = rememberLazyListState()

    var isScrolling by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.onEvent(ChatScreenEvents.OnAudioPermissionGranted)
    }

    ObserveAsEvents(viewModel.uiEvent) { event ->
        when(event){
            UiEvent.BackClick -> navController.popBackStack()
            is UiEvent.Navigation -> navController.navigate(route = event.route)
            is UiEvent.RequestPermission -> launcher.launch(event.permission)
            is UiEvent.ToastMessage -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            is UiEvent.NavigateToCallActivity -> {
                val fullScreenIntent = Intent(context, CallActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("callId", event.callId)
                    putExtra("otherUserId", event.otherUserId)
                    putExtra("otherUserName", event.otherUserName)
                }
                context.startActivity(fullScreenIntent)
            }
        }
    }

    LaunchedEffect(state.messages) {
        if (state.messages.isNotEmpty()) {
            listState.scrollToItem(state.messages.lastIndex)
        }
    }

    // Observe scroll state
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .collectLatest { scrolling ->
                isScrolling = scrolling
                if (!scrolling) {
                    viewModel.onEvent(ChatScreenEvents.OnStopScrolling)
                }
            }
    }
    // Collect scrolling updates
    LaunchedEffect(listState.firstVisibleItemIndex) {
        viewModel.onEvent(ChatScreenEvents.OnScroll(listState.firstVisibleItemIndex))
    }
    LaunchedEffect(state.scrollPosition) {
        val index = state.messages.lastIndex
        if (index > 0) {
            listState.scrollToItem(state.scrollPosition)
        }
    }

    if (state.isScreenLoading) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Loading ..")
        }
    } else {
        Scaffold(
            modifier = Modifier.imePadding(),
            topBar = {
                ChatAppTopBar(state.otherUser!!, viewModel::onEvent, navController)
            },
            bottomBar = {
                ChatBottomBar(state, viewModel::onEvent)
            }
        )
        { innerPadding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {

                ChatList(state = state, listState = listState, onEvent = viewModel::onEvent)
                AnimatedVisibility(
                    visible = state.isDateLabelVisible,
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    DateLabel(date = state.dateLabelText)
                }

            }

        }
    }

}







