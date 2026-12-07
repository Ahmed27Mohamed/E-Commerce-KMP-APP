package com.a2004256_ahmedmohamed.ecommercealhag.ui_ux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun UserProfileAvatar(
    userProfileImage: String?
) {
    val gradientColors = listOf(
        Color(0xFF5ED3A2),
        Color(0xFF0D7355),
        Color(0xFF14926C),
        Color(0xFF5ED3A2)
    )

    Box(
        modifier = Modifier
            .size(110.dp)
            .border(
                width = 3.5.dp,
                brush = Brush.sweepGradient(gradientColors),
                shape = CircleShape
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color(0xFFEFEFEF)),
            contentAlignment = Alignment.Center
        ) {
            if (!userProfileImage.isNullOrBlank()) {
                Base64Image(
                    base64String = userProfileImage,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = "صورة المستخدم"
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(50.dp)
                )
            }
        }
    }
}