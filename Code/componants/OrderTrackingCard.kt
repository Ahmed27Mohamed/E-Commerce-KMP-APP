package com.a2004256_ahmedmohamed.ecommercealhag.ui_ux

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.a2004256_ahmedmohamed.ecommercealhag.pages.TrackingStepItem
import com.a2004256_ahmedmohamed.ecommercealhag.ui.theme.mainColor
import com.a2004256_ahmedmohamed.ecommercealhag.ui_ux.Base64Image
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun OrderTrackingCard(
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

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFFF8E1)
                ) {
                    Text(
                        text = "متابعة لحظية",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF57C00),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "مسار الشحنة المباشر",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = null,
                        tint = mainColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            TrackingStepItem(
                title = "تم تأكيد الطلب",
                subtitle = "تمت مراجعة بيانات الطلب والمخزون بنجاح",
                statusText = when {
                    step > 1 -> "مكتمل"
                    step == 1 -> "قيد المعالجة"
                    else -> "في الانتظار"
                },
                isCompleted = step > 1,
                isCurrent = step == 1,
                hasConnector = true
            )

            TrackingStepItem(
                title = "التجهيز والتغليف",
                subtitle = if (step >= 2) "تم تجهيز المنتجات بعناية فائقة" else "جاري تجهيز المنتجات عند التأكيد",
                statusText = when {
                    step > 2 -> "مكتمل"
                    step == 2 -> "جاري التجهيز"
                    else -> "قريباً"
                },
                isCompleted = step > 2,
                isCurrent = step == 2,
                hasConnector = true
            )

            TrackingStepItem(
                title = if (step >= 3) "جاري التوصيل مع المندوب 🚚" else "التوصيل مع المندوب",
                subtitle = if (step >= 3) "الشحنة في طريقها إليك الآن" else "سيتم تسليم الشحنة للمندوب فور تجهيزها",
                statusText = when {
                    step > 3 -> "مكتمل"
                    step == 3 -> "قيد التحرك"
                    else -> "قريباً"
                },
                isCompleted = step > 3,
                isCurrent = step == 3,
                hasConnector = true
            )

            TrackingStepItem(
                title = if (step == 4) "تم التسليم للعميل 🎉" else "تم التسليم للعميل",
                subtitle = if (step == 4) "تم تسليم الطلب بنجاح. شكراً لتسوقك معنا!" else "الموعد المتوقع للتسليم قريباً",
                statusText = if (step == 4) "تم الاستلام" else "قريباً",
                isCompleted = step == 4,
                isCurrent = step == 4,
                hasConnector = false
            )
        }
    }
}