package com.a2004256_ahmedmohamed.ecommercealhag.ui_ux

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.a2004256_ahmedmohamed.ecommercealhag.screens.BottomTabItem
import com.a2004256_ahmedmohamed.ecommercealhag.ui.theme.DarkBackground
import org.jetbrains.compose.resources.painterResource

@Composable
fun CustomFloatingBottomBar(
    items: List<BottomTabItem>,
    selectedIndex: Int,
    cartBadgeCount: Int = 0,
    onTabSelected: (Int, BottomTabItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val barBackgroundColor = Color(0xFF1C1C1E)
    val activeColor = Color(0xFF6C5CE7)
    val outerGlowColor = Color(0xFF8C7CFF).copy(alpha = 0.35f)
    val inactiveColor = Color(0xFF999999)

    Box(
        modifier = modifier
            .fillMaxWidth()
//            .padding(vertical = 8.dp)
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
//            shape = RoundedCornerShape(24.dp),
            color = barBackgroundColor,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == selectedIndex

                    val itemColor by animateColorAsState(
                        targetValue = if (isSelected) activeColor else inactiveColor,
                        animationSpec = spring(stiffness = 300f)
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 1.0f,
                        animationSpec = spring(stiffness = 400f, dampingRatio = 0.6f)
                    )

                    if (index == 2) {
                        Spacer(modifier = Modifier.width(56.dp))
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    onTabSelected(index, item)
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Icon(
                                painter = painterResource(item.icon),
                                contentDescription = item.title,
                                modifier = Modifier
                                    .size(20.dp)
                                    .scale(iconScale),
                                tint = itemColor
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.title,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = itemColor
                            )
                        }
                    }
                }
            }
        }

        val centerItem = items.getOrNull(2)
        if (centerItem != null) {
            val isCenterSelected = selectedIndex == 2

            val centerBgColor by animateColorAsState(
                targetValue = if (isCenterSelected) activeColor else Color(0xFF2C2C2E),
                animationSpec = spring(stiffness = 300f)
            )
            val centerScale by animateFloatAsState(
                targetValue = if (isCenterSelected) 1.08f else 1.0f,
                animationSpec = spring(stiffness = 400f, dampingRatio = 0.6f)
            )

            Box(
                modifier = Modifier
                    .offset(y = (-12).dp)
                    .size(62.dp)
                    .scale(centerScale)
                    .background(outerGlowColor, CircleShape)
                    .padding(5.dp)
                    .clip(CircleShape)
                    .background(centerBgColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onTabSelected(2, centerItem)
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        painter = painterResource(centerItem.icon),
                        contentDescription = centerItem.title,
                        modifier = Modifier
                            .size(26.dp)
                            .padding(2.dp),
                        tint = Color.White
                    )

                    if (cartBadgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .offset(x = 8.dp, y = (-6).dp)
                                .size(18.dp)
                                .background(Color(0xFFE53935), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (cartBadgeCount > 99) "+99" else "$cartBadgeCount",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}