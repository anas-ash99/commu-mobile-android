package com.commu.mobile.presentation.ui.chat_screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun DateLabel(modifier: Modifier = Modifier, date:String){
    Box(
        modifier
            .padding(top = 5.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x57020202))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(date, modifier = Modifier.align(Alignment.Center), color = Color.White)
    }

}

@Preview(showBackground = true)
@Composable
fun DateLabelPreview() {
    DateLabel(date = "Today")
}