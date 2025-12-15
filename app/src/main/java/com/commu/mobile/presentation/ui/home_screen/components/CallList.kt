package com.commu.mobile.presentation.ui.home_screen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.commu.mobile.model.Call
import com.commu.mobile.presentation.events.HomeScreenEvents

@Composable
fun CallList(
    modifier: Modifier = Modifier,
    calls: List<Call>,
    loggerIdUserId: String,
    onEvents: (HomeScreenEvents) -> Unit
) {
    LazyColumn(
        modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        items(calls) { call ->
            CallItem(
                call = call,
                loggedInUserId = loggerIdUserId,
                onCallClick = {onEvents(HomeScreenEvents.OnCallItemClick(call.id))}
            )

        }

    }
}


