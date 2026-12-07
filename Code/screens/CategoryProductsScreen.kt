class CategoryProductsScreen(private val categoryName: String) : Screen {
    @Composable
    override fun Content() {
        CategoryProductsContent(categoryName = categoryName)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryProductsContent(
    categoryName: String,
    repository: FirebaseRepository = FirebaseRepository.FirebaseRepositoryProvider.instance
) {
    val navigator = LocalNavigator.currentOrThrow
    val coroutineScope = rememberCoroutineScope()

    val currentUser = Firebase.auth.currentUser
    val userId = remember(currentUser) { currentUser?.uid ?: "guest_user" }

    val allProducts by repository.getProductsFlow().collectAsState()
    val favoriteProducts by repository.getFavoritesFlow(userId)
        .collectAsState(initial = emptyList())

    val categoryProducts = remember(allProducts, categoryName) {
        if (categoryName == "الكل") allProducts
        else allProducts.filter { it.categoryName == categoryName }
    }

    val subFilters = remember(categoryProducts) {
        listOf(
            "الكل (${categoryProducts.size})",
            "الأكثر مبيعاً",
            "طازج اليوم",
            "عروض مميزة"
        )
    }
    var selectedFilterIndex by remember { mutableStateOf(0) }

    var isGridView by remember { mutableStateOf(true) }

    val filteredCategoryProducts = remember(categoryProducts, selectedFilterIndex) {
        when (selectedFilterIndex) {
            1 -> categoryProducts.filter {
                it.name.contains("مبيع", ignoreCase = true) ||
                        it.description.contains("مبيع", ignoreCase = true)
            }

            2 -> categoryProducts.filter {
                it.name.contains("طازج", ignoreCase = true) ||
                        it.description.contains("طازج", ignoreCase = true) ||
                        it.name.contains("مقرمش", ignoreCase = true)
            }

            3 -> categoryProducts.filter { it.oldPrice != null && it.oldPrice!! > it.price }
            else -> categoryProducts
        }
    }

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
                                color = Color.White,
                                shadowElevation = 3.dp
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.logo),
                                        contentDescription = "شعار التطبيق",
                                        modifier = Modifier.size(38.dp),
                                        tint = Color.Unspecified
                                    )
                                }
                            }
                            Text(
                                text = categoryName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = mainColor
                            )
                        }
                        Row(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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
                                        tint = mainColor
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
                                        tint = mainColor
                                    )
                                }
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navigator.pop() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "رجوع",
                            tint = mainColor
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFF9F9F6)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    reverseLayout = true
                ) {
                    items(subFilters.size) { index ->
                        val isSelected = selectedFilterIndex == index
                        Surface(
                            modifier = Modifier.clickable { selectedFilterIndex = index },
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) mainColor else Color.White,
                            border = if (!isSelected) BorderStroke(1.dp, Color.LightGray) else null
                        ) {
                            Text(
                                text = subFilters[index],
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color.DarkGray,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { isGridView = true },
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    if (isGridView) mainColor.copy(alpha = 0.1f) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = "عرض شبكي",
                                tint = if (isGridView) mainColor else Color.DarkGray
                            )
                        }

                        IconButton(
                            onClick = { isGridView = false },
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    if (!isGridView) mainColor.copy(alpha = 0.1f) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.ViewList,
                                contentDescription = "عرض قائمة",
                                tint = if (!isGridView) mainColor else Color.Gray
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.clickable { },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الأكثر طلباً",
                            fontSize = 13.sp,
                            color = mainColor,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = mainColor
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "الفلاتر", fontSize = 13.sp, color = Color.DarkGray)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (filteredCategoryProducts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "لا توجد منتجات مطابقة حالياً",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                } else {
                    if (isGridView) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(filteredCategoryProducts) { product ->
                                val isFavorite = favoriteProducts.any { it.id == product.id }

                                CategoryProductCard(
                                    product = product,
                                    isFavorite = isFavorite,
                                    onProductClick = {
                                        navigator.push(ProductDetailsScreen(product = product))
                                    },
                                    onFavoriteClick = {
                                        coroutineScope.launch {
                                            repository.toggleFavorite(userId, product, !isFavorite)
                                        }
                                    },
                                    onAddToCartClick = {
                                        coroutineScope.launch {
                                            repository.updateCartItem(userId, product, 1)
                                        }
                                    }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(filteredCategoryProducts) { product ->
                                val isFavorite = favoriteProducts.any { it.id == product.id }

                                CategoryProductListItem(
                                    product = product,
                                    isFavorite = isFavorite,
                                    onProductClick = {
                                        navigator.push(ProductDetailsScreen(product = product))
                                    },
                                    onFavoriteClick = {
                                        coroutineScope.launch {
                                            repository.toggleFavorite(userId, product, !isFavorite)
                                        }
                                    },
                                    onAddToCartClick = {
                                        coroutineScope.launch {
                                            repository.updateCartItem(userId, product, 1)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryProductCard(
    product: ProductItem,
    isFavorite: Boolean,
    onProductClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAddToCartClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF5F5F5))
            ) {
                Base64Image(
                    base64String = product.imageUrls.firstOrNull() ?: "",
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .padding(6.dp)
                        .align(Alignment.TopEnd)
                        .size(32.dp)
                        .background(Color.White.copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "مفضلة",
                        tint = if (isFavorite) Color.Red else Color.DarkGray,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Surface(
                    modifier = Modifier
                        .padding(6.dp)
                        .align(Alignment.TopStart),
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFE8F5E9)
                ) {
                    Text(
                        text = "متوفر",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = mainColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = product.description,
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    if (product.oldPrice != null && product.oldPrice!! > product.price) {
                        Text(
                            text = "${product.oldPrice?.toInt()} ج.م",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                    Text(
                        text = "${product.price.toInt()} ج.م",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = mainColor
                    )
                }

                IconButton(
                    onClick = onAddToCartClick,
                    modifier = Modifier
                        .size(32.dp)
                        .background(mainColor, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "إضافة للسلة",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryProductListItem(
    product: ProductItem,
    isFavorite: Boolean,
    onProductClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAddToCartClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF5F5F5))
            ) {
                Base64Image(
                    base64String = product.imageUrls.firstOrNull() ?: "",
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .padding(4.dp)
                        .align(Alignment.TopEnd)
                        .size(28.dp)
                        .background(Color.White.copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "مفضلة",
                        tint = if (isFavorite) Color.Red else Color.DarkGray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = product.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.description,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (product.oldPrice != null && product.oldPrice!! > product.price) {
                        Text(
                            text = "${product.oldPrice?.toInt()} ج.م",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                    Text(
                        text = "${product.price.toInt()} ج.م",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = mainColor
                    )
                }
            }

            IconButton(
                onClick = onAddToCartClick,
                modifier = Modifier
                    .size(38.dp)
                    .background(mainColor, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "إضافة للسلة",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}