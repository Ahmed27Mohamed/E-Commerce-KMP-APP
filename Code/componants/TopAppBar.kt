package com.a2004256_ahmedmohamed.ecommercealhag.ui_ux

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.a2004256_ahmedmohamed.ecommercealhag.ui.theme.mainColor
import com.a2004256_ahmedmohamed.ecommercealhag.ui.theme.white

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar(title: String, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    CenterAlignedTopAppBar(
        title = { Text(title, color = Color.White) },
        modifier = modifier.fillMaxWidth(),
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(painter = BackArrowIcon(), modifier = Modifier.size(30.dp), contentDescription = "Back", tint = white)
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = mainColor
        )
    )
}

fun calculateItemPrice(product: ProductItem, amount: Int): Double {
    return if (product.isWeightBased) {
        (product.price / 1000.0) * amount
    } else {
        product.price * amount
    }
}
fun formatQuantityText(isWeightBased: Boolean, amount: Int): String {
    return if (isWeightBased) {
        if (amount >= 1000) {
            val kilos = amount / 1000.0
            val formattedKilos = if (kilos % 1.0 == 0.0) kilos.toInt().toString() else kilos.toString()
            "$formattedKilos كيلو"
        } else {
            "$amount جرام"
        }
    } else {
        "$amount"
    }
}