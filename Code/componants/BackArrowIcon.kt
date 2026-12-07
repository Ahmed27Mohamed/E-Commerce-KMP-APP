package com.a2004256_ahmedmohamed.ecommercealhag.ui_ux

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.a2004256_ahmedmohamed.ecommercealhag.ui_ux.language.AppLanguage
import com.a2004256_ahmedmohamed.ecommercealhag.ui_ux.language.LocalAppLanguage
import ecommerce.composeapp.generated.resources.Res
import ecommerce.composeapp.generated.resources.left1arrow
import ecommerce.composeapp.generated.resources.left1arrow1ios
import ecommerce.composeapp.generated.resources.right1arrow
import ecommerce.composeapp.generated.resources.right1arrow1ios
import org.jetbrains.compose.resources.painterResource

@Composable
fun BackArrowIcon(): Painter {
    val languageState = LocalAppLanguage.current
    val icon = when (languageState.value) {
        AppLanguage.AR -> Res.drawable.right1arrow
        AppLanguage.EN -> Res.drawable.left1arrow
    }
    return painterResource(icon)
}

@Composable
fun BackArrowIconiOS(): Painter {
    val languageState = LocalAppLanguage.current
    val icon = when (languageState.value) {
        AppLanguage.AR -> Res.drawable.left1arrow1ios
        AppLanguage.EN -> Res.drawable.right1arrow1ios
    }
    return painterResource(icon)
}