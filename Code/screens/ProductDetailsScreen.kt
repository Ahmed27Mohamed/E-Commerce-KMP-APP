data class ProductDetailsScreen(
    val product: ProductItem
) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val repository: FirebaseRepository = FirebaseRepository.FirebaseRepositoryProvider.instance
        val productsList by repository.getProductsFlow().collectAsState(initial = emptyList())
        val currentProduct = productsList.find { it.id == product.id } ?: product
        ProductDetailsContent(
            product = currentProduct,
            onBackClick = { navigator.pop() },
            repository = repository
        )
    }
}

@Composable
fun ProductDetailsContent(
    product: ProductItem,
    onBackClick: () -> Unit,
    repository: FirebaseRepository
) {
    val navigator = LocalNavigator.currentOrThrow
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val initialQuantity = if (product.isWeightBased) 100 else 1
    var quantity by remember { mutableIntStateOf(initialQuantity) }
    var isDescriptionExpanded by remember { mutableStateOf(false) }
    var isWarrantyExpanded by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(pageCount = { product.imageUrls.size })
    val userId = remember { Firebase.auth.currentUser?.uid ?: "guest_user" }

    val cartItems by repository.getCartFlow(userId).collectAsState(initial = emptyList())

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 5.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                val existingItem = cartItems.find { it.product.id == product.id }
                                val currentQuantity = existingItem?.quantity ?: 0
                                val isWeightBased = product.isWeightBased
                                val minQuantity = if (isWeightBased) 100 else 1
                                val step = if (isWeightBased) 50 else 1
                                val newQuantity = if (currentQuantity == 0) {
                                    minQuantity
                                } else {
                                    currentQuantity + step
                                }
                                repository.updateCartItem(userId, product, newQuantity)
                                val result = snackbarHostState.showSnackbar(
                                    message = "تمت إضافة ${product.name} إلى السلة بنجاح",
                                    actionLabel = "عرض السلة",
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    // navigator.push(CartPage())
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.5.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = mainColor)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "السلة",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "السلة",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                val existingItem = cartItems.find { it.product.id == product.id }
                                val currentQuantity = existingItem?.quantity ?: 0
                                val newQuantity = currentQuantity + quantity
                                repository.updateCartItem(userId, product, newQuantity)
                                navigator.push(CheckoutPage(paymentSessionCreator = CloudflarePaymobSessionCreator()))
                            }
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = mainColor)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "اشتري الآن مباشرة",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9F9F6))
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(bottom = 2.dp)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .background(Color(0xFFEFEFEF))
                ) {
                    if (product.imageUrls.isNotEmpty()) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            Base64Image(
                                base64String = product.imageUrls[page],
                                modifier = Modifier.fillMaxSize(),
                                contentDescription = product.name
                            )
                        }
                    }

                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .padding(16.dp)
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.85f), CircleShape)
                            .align(Alignment.TopStart)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "رجوع",
                            tint = Color.Black
                        )
                    }

                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopEnd),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (product.oldPrice != null && product.oldPrice > product.price) {
                            val savings = (product.oldPrice - product.price).toInt()
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFFFB300), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "وفر $savings ج.م",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                        }

                        if (!product.video.isNullOrEmpty()) {
                            Row(
                                modifier = Modifier
                                    .background(Color.White, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "فيديو العناية",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0D7355)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "فيديو",
                                    tint = Color(0xFF0D7355),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(product.imageUrls.size) { index ->
                            val isSelected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .size(
                                        width = if (isSelected) 16.dp else 6.dp,
                                        height = 6.dp
                                    )
                                    .background(
                                        color = if (isSelected) mainColor else Color.LightGray,
                                        shape = RoundedCornerShape(3.dp)
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "SKU: ${product.id}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = product.categoryName.ifBlank { "قسم عام" },
                                fontSize = 12.sp,
                                color = mainColor,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = mainColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = product.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = product.description,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .background(Color(0xFFE0F2F1), RoundedCornerShape(16.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(mainColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = product.stockNote ?: "جاهز للشحن الفوري",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = mainColor
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (product.oldPrice != null && product.oldPrice > product.price) {
                                Text(
                                    text = "${product.oldPrice} ج.م",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    style = TextStyle(textDecoration = TextDecoration.LineThrough)
                                )
                            }
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${product.price}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = mainColor
                                )
                                Text(
                                    text = "ج.م",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = mainColor,
                                    modifier = Modifier.padding(start = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    val isWeightBased = product.isWeightBased
                    val minQuantity = if (isWeightBased) 100 else 1
                    val step = if (isWeightBased) 50 else 1

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFFF5F5F5), RoundedCornerShape(25.dp))
                                .padding(4.dp)
                        ) {
                            IconButton(
                                onClick = { quantity += step },
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color.White, CircleShape)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "زيادة", tint = Color.Black, modifier = Modifier.size(16.dp))
                            }

                            Text(
                                text = formatQuantityText(isWeightBased, quantity),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )

                            IconButton(
                                onClick = { if (quantity > minQuantity) quantity -= step },
                                enabled = quantity > minQuantity,
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color.White, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "نقصان",
                                    tint = if (quantity > minQuantity) Color.Black else Color.LightGray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "الكمية",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            val totalPrice = calculateItemPrice(product, quantity)
                            Text(
                                text = "السعر الإجمالي: ${totalPrice.toInt()} ج.م",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, tint = mainColor, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "توصيل سريع", fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text(text = "خلال ساعات", fontSize = 9.sp, color = Color.Gray, textAlign = TextAlign.Center)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(imageVector = Icons.Default.Verified, contentDescription = null, tint = mainColor, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "جودة عالية", fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text(text = "طازجة ومضمونة", fontSize = 9.sp, color = Color.Gray, textAlign = TextAlign.Center)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(imageVector = Icons.Default.Payment, contentDescription = null, tint = mainColor, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "الدفع متاح", fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text(text = "كاش أو بطاقة", fontSize = 9.sp, color = Color.Gray, textAlign = TextAlign.Center)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isDescriptionExpanded = !isDescriptionExpanded },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isDescriptionExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color.Gray
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "تفاصيل ووصف المنتج", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = mainColor, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (isDescriptionExpanded) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = product.description.ifBlank { "لا يوجد وصف إضافي متوفر حالياً للمنتج." },
                                    fontSize = 12.sp,
                                    color = Color.DarkGray,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isWarrantyExpanded = !isWarrantyExpanded },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isWarrantyExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color.Gray
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "سياسة الاستبدال والارتجاع", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = null, tint = mainColor, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (isWarrantyExpanded) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "يمكنك معاينة المنتج عند الاستلام فوراً مع المندوب وضمان جودة واستبدال المنتجات الطازجة خلال 24 ساعة.",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F4F8))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "تسوق كزائر بدون أي تعقيد",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0277BD)
                            )
                            Text(
                                text = "لا يتطلب الشراء إنشاء حساب مسبق أو إدخال كلمات مرور",
                                fontSize = 11.sp,
                                color = Color(0xFF546E7A)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = null,
                            tint = Color(0xFF0277BD),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}