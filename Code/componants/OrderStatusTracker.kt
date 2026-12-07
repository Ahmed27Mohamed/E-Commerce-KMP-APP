package com.a2004256_ahmedmohamed.ecommercealhag.ui_ux

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.a2004256_ahmedmohamed.ecommercealhag.copyToClipboard
import com.a2004256_ahmedmohamed.ecommercealhag.data.FirebaseRepository
import com.a2004256_ahmedmohamed.ecommercealhag.openLink
import com.a2004256_ahmedmohamed.ecommercealhag.ui.theme.mainColor
import com.a2004256_ahmedmohamed.ecommercealhag.ui_ux.Base64Image
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth

@Composable
fun OrderStatusTracker(
    status: String,
    modifier: Modifier = Modifier
) {
    val step = when (status.trim()) {
        "مؤكد", "تم التأكيد" -> 1
        "مجهز", "جاري التحضير" -> 2
        "في الطريق", "جاري التوصيل", "Processing", "Pending" -> 3
        "تم التسليم", "مستلم", "Complete", "Completed" -> 4
        else -> 1
    }

    val activeColor = mainColor
    val inactiveColor = Color.LightGray
    val inactiveTextColor = Color.Gray

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (step >= 1) "مؤكد ✓" else "مؤكد",
            fontSize = 10.sp,
            color = if (step >= 1) activeColor else inactiveTextColor,
            fontWeight = if (step >= 1) FontWeight.Bold else FontWeight.Normal
        )

        HorizontalDivider(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            color = if (step >= 2) activeColor else inactiveColor,
            thickness = 2.dp
        )

        Text(
            text = if (step >= 2) "مجهز ✓" else "مجهز",
            fontSize = 10.sp,
            color = if (step >= 2) activeColor else inactiveTextColor,
            fontWeight = if (step >= 2) FontWeight.Bold else FontWeight.Normal
        )

        HorizontalDivider(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            color = if (step >= 3) activeColor else inactiveColor,
            thickness = 2.dp
        )

        Text(
            text = if (step >= 3) "في الطريق 🚚" else "في الطريق",
            fontSize = 10.sp,
            color = if (step >= 3) activeColor else inactiveTextColor,
            fontWeight = if (step >= 3) FontWeight.Bold else FontWeight.Normal
        )

        HorizontalDivider(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            color = if (step >= 4) activeColor else inactiveColor,
            thickness = 2.dp
        )

        Text(
            text = if (step >= 4) "تم التسليم 🎉" else "التسليم",
            fontSize = 10.sp,
            color = if (step >= 4) activeColor else inactiveTextColor,
            fontWeight = if (step >= 4) FontWeight.Bold else FontWeight.Normal
        )
    }
}