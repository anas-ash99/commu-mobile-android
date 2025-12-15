package com.commu.mobile.presentation.ui.chat_screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.commu.mobile.presentation.events.ChatScreenEvents
import com.commu.mobile.presentation.state.ChatScreenState
import com.commu.mobile.utils.getDateForChat
import com.commu.mobile.utils.getLocalDate


@Composable
fun ChatList(
    modifier: Modifier = Modifier,
    listState: LazyListState,
    state: ChatScreenState,
    onEvent:(ChatScreenEvents) -> Unit
) {

    LazyColumn(
        state = listState,
        modifier = modifier
            .background(Color(0xFFf3f3f3))
            .fillMaxSize()
    ) {
        itemsIndexed(state.messages) { index , message ->
            val date = message.createdAt.getDateForChat()
            val messageLocalDate = message.createdAt.getLocalDate()
            if (index == 0 || (index > 0 && messageLocalDate != state.messages[index - 1].createdAt.getLocalDate())){
                Box {
                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DateLabel(modifier = Modifier.align(Alignment.Center), date = date)
                    }
                }
            }
            MessageItem(message, state.loggedInUser!!.id, onEvent)
        }
    }

}