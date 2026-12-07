package com.a2004256_ahmedmohamed.ecommercealhag.ui_ux

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.a2004256_ahmedmohamed.ecommercealhag.ui.theme.mainColor
import com.seiko.imageloader.model.ImageRequest
import com.seiko.imageloader.rememberImagePainter
import kotlinx.coroutines.delay
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@Composable
fun AutoImageSlider(
    imageUrls: List<String>,
    modifier: Modifier = Modifier,
    slideDurationMs: Long = 3000L
) {
    if (imageUrls.isEmpty()) return

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { imageUrls.size })

    LaunchedEffect(pagerState.pageCount) {
        while (true) {
            delay(slideDurationMs)
            if (imageUrls.isNotEmpty()) {
                val nextPage = (pagerState.currentPage + 1) % imageUrls.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val currentImage = imageUrls[page]
                Base64Image(
                    base64String = currentImage,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(imageUrls.size) { index ->
                val isSelected = index == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(if (isSelected) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) mainColor else Color.LightGray)
                )
            }
        }
    }
}

@Composable
fun AutoImageSlider2(
    imageUrls: List<String>,
    modifier: Modifier = Modifier,
    slideDurationMs: Long = 3000L
) {
    if (imageUrls.isEmpty()) return

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { imageUrls.size })

    LaunchedEffect(pagerState.pageCount) {
        while (true) {
            delay(slideDurationMs)
            if (imageUrls.isNotEmpty()) {
                val nextPage = (pagerState.currentPage + 1) % imageUrls.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val currentImage = imageUrls[page]
            Base64Image(
                base64String = currentImage,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (imageUrls.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
                    .background(
                        color = Color.Black.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(imageUrls.size) { index ->
                    val isSelected = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .size(if (isSelected) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) mainColor else Color.LightGray)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalEncodingApi::class)
@Composable
fun Base64Image(
    base64String: String,
    modifier: Modifier = Modifier,
    contentDescription: String = "صورة المنتج"
) {

    val cleanString = remember(base64String) { base64String.trim() }

    if (cleanString.startsWith("http://") || cleanString.startsWith("https://")) {
        val painter = rememberImagePainter(request = ImageRequest(data = cleanString))
        Image(
            painter = painter,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {

        val imageBytes = remember(base64String) {
            try {
                val pureBase64 = if (base64String.startsWith("data:")) {
                    base64String.substringAfter(",")
                } else {
                    base64String
                }
                Base64.decode(pureBase64)
            } catch (e: Exception) {
                null
            }
        }

        if (imageBytes != null) {
            val painter = rememberImagePainter(request = ImageRequest(data = imageBytes))
            Image(
                painter = painter,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = modifier.background(Color(0xFFF0F0F0)),
                contentAlignment = Alignment.Center
            ) {
                // يمكن وضع أيقونة تحميل أو شكل فارغ هنا
            }
        }
    }
}