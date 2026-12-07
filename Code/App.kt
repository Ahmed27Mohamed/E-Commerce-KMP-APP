@Composable
fun App() {
   val languageState = remember { mutableStateOf(LanguageSettings.getSavedLanguage()) }

   val layoutDirection = when (languageState.value) {
      AppLanguage.AR -> LayoutDirection.Rtl
      AppLanguage.EN -> LayoutDirection.Ltr
   }

    RequestAppPermissions { allGranted ->
        if (allGranted) {
            println("تم منح جميع صلاحيات الموقع والإشعارات بنجاح!")
        } else {
            println("تم رفض بعض الصلاحيات.")
        }
    }

   CompositionLocalProvider(
      LocalAppLanguage provides languageState,
      LocalLayoutDirection provides layoutDirection
   ) {
      AdsAppTheme {
         InternetWrapper {
          SetStatusBarColor(
              statusBarColor = Color.Transparent,
              useDarkIcons = true
          )
          Surface(
              modifier = Modifier.fillMaxSize(),
              color = MaterialTheme.colorScheme.background
          ) {
              Navigator(SplashScreen())
          }
        }
      }
   }
}