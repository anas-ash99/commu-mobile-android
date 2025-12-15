package com.commu.mobile.presentation.ui.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ProfileAvatarPlaceholder(size: androidx.compose.ui.unit.Dp = 140.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(Color.Gray.copy(alpha = 0.3f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = "Avatar",
            tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(size / 2)
        )
    }
}