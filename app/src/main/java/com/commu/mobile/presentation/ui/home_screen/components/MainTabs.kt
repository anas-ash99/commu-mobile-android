package com.commu.mobile.presentation.ui.home_screen.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.commu.mobile.R

@Composable
fun MainTabs(selectedTabIndex: Int, onTabSelected:(Int) -> Unit) {
    val tabs = listOf("Chats", "Calls")

    TabRow(
        selectedTabIndex = selectedTabIndex,
        contentColor = Color.Black,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                color = Color.Black // Indicator color
            )
        }
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = selectedTabIndex == index,
                onClick = { onTabSelected(index) },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (index == 0) {
                            Icon(
                                painter = painterResource(id = R.drawable.chats),
                                "chat icon",
                                Modifier
                                    .size(25.dp)
                                    .padding(end = 2.dp)
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.phone),
                                contentDescription = "phone",
                                Modifier.size(25.dp)
                            )
                        }
                        Spacer(Modifier.width(5.dp))
                        Text(title, fontSize = 17.sp)
                    }
                }
            )
        }
    }

}
