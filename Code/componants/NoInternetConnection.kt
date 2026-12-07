package com.a2004256_ahmedmohamed.ecommercealhag.ui_ux

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.a2004256_ahmedmohamed.ecommercealhag.isOnline
import com.a2004256_ahmedmohamed.ecommercealhag.ui.theme.mainColor
import com.a2004256_ahmedmohamed.ecommercealhag.ui_ux.language.LocalAppLanguage
import com.a2004256_ahmedmohamed.ecommercealhag.ui_ux.language.Strings
import ecommerce.composeapp.generated.resources.Res
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun InternetWrapper(content: @Composable () -> Unit) {
    var isConnected by remember { mutableStateOf(true) }
    val languageState = LocalAppLanguage.current.value

    LaunchedEffect(Unit) {
        isConnected = isOnline()
    }

    if (isConnected) {
        content()
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
//            Icon(
//                painter = painterResource(Res.drawable.nointernet),
//                contentDescription = null,
//                tint = mainColor,
//                modifier = Modifier.size(150.dp)
//            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = Strings.get("no_internet", languageState),
                fontSize = 20.sp,
                color = mainColor
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    CoroutineScope(Dispatchers.Default).launch {
                        isConnected = isOnline()
                    }
                },
                colors = ButtonDefaults.buttonColors(mainColor),
                modifier = Modifier.width(150.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = Strings.get("re_connecion", languageState),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}