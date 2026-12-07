package com.a2004256_ahmedmohamed.ecommercealhag.ui_ux.language

import androidx.compose.runtime.*
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection

val LocalAppLanguage = staticCompositionLocalOf { mutableStateOf(AppLanguage.AR) }

@Composable
fun AppLanguageProvider(
    languageState: MutableState<AppLanguage>,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalAppLanguage provides languageState,
        LocalLayoutDirection provides when (languageState.value) {
            AppLanguage.AR -> LayoutDirection.Rtl
            AppLanguage.EN -> LayoutDirection.Ltr
        }
    ) {
        content()
    }
}