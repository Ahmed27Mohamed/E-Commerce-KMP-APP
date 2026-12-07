class HomeScreen : Screen {
    @Suppress("SuspiciousIndentation")
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        InternetWrapper {
        HomeContent(navigator)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, InternalVoyagerApi::class)
@Composable
fun HomeContent(
    navigator: Navigator,
    repository: FirebaseRepository = FirebaseRepository.FirebaseRepositoryProvider.instance
) {

    val languageState = LocalAppLanguage.current
    var namePage by rememberSaveable { mutableStateOf("الرئيسية") }
    var currentTabIndex by rememberSaveable { mutableStateOf(0) }

    val currentUser = Firebase.auth.currentUser
    val userId = remember(currentUser) { currentUser?.uid ?: "guest_user" }

    val cartItems by repository.getCartFlow(userId).collectAsState(initial = emptyList())
    val cartBadgeCount = remember(cartItems) { cartItems.sumOf { it.quantity } }

    val coroutineScope = rememberCoroutineScope()
    if (currentUser != null) {
        coroutineScope.launch {
            repository.saveUserFcmToken(currentUser.uid)
        }
    }

    val screens = listOf(
        BottomTabItem(
            "الرئيسية",
            HomePage(),
            Res.drawable.store
        ),
        BottomTabItem(
            "الأقسام",
            CategoriesPage(),
            Res.drawable.category
        ),
        BottomTabItem(
            "السلة",
            CartPage(),
            Res.drawable.cart
        ),
        BottomTabItem(
            "المفضلة",
            FavoritePage(),
            Res.drawable.save
        ),
        BottomTabItem(
            "حسابك",
            ProfilePage(),
            Res.drawable.profile
        ),
    )

    val currentTab = screens[currentTabIndex].screen

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.align(Alignment.CenterStart),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .padding(end = 16.dp)
                                    .size(45.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.background,
                                shadowElevation = 3.dp
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.logo),
                                        contentDescription = "شعار التطبيق",
                                        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(14.dp)),
                                        tint = Color.Unspecified
                                    )
                                }
                            }
                            Text(
                                text = namePage,
                                fontSize = 20.sp,
                                color = Color.Black
                            )
                        }
                        Row(modifier = Modifier.align(Alignment.CenterEnd)) {
                            IconButton(
                                onClick = {
                                    navigator.push(GiftScreen())
                                },
                                modifier = Modifier.size(33.dp),
                            ) {
                                Box {
                                    Icon(
                                        painter = painterResource(Res.drawable.gift),
                                        contentDescription = "gift",
                                        tint = Color.Black
                                    )
                                }
                            }
                            Spacer(Modifier.width(24.dp))
                            IconButton(
                                onClick = {
                                    openLink("https://wa.me/+201012234037")
                                },
                                modifier = Modifier.size(33.dp),
                            ) {
                                Box {
                                    Icon(
                                        painter = painterResource(Res.drawable.contact),
                                        contentDescription = "call me",
                                        tint = Color.Black
                                    )
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = MaterialTheme.colorScheme.primary
                ),
            )
        },
        bottomBar = {
            CustomFloatingBottomBar(
                items = screens,
                selectedIndex = currentTabIndex,
                cartBadgeCount = cartBadgeCount,
                onTabSelected = { index, item ->
                    currentTabIndex = index
                    namePage = item.title
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            currentTab.Content()
        }
    }

}

data class BottomTabItem(
    val title: String,
    val screen: Screen,
    val icon: DrawableResource
)
