class FirebaseRepository {

    private val database = Firebase.database
    private val userProfileCache = mutableMapOf<String, StateFlow<UserItem?>>()
    private val ordersStatsCache = mutableMapOf<String, StateFlow<Pair<Int, Double>>>()
    private val favoritesCache = mutableMapOf<String, StateFlow<List<ProductItem>>>()
    private var adBannerCache: StateFlow<String>? = null
    private var favoritesCountCache: MutableMap<String, StateFlow<Int>> = mutableMapOf()
    private var userOrdersStatsCache: MutableMap<String, StateFlow<Pair<Int, Double>>> = mutableMapOf()

    private val productsStateFlow: StateFlow<List<ProductItem>> by lazy {
        database.reference("products")
            .valueEvents
            .map { snapshot ->
                snapshot.children.mapNotNull { child ->
                    try {
                        child.value<ProductItem>()
                    } catch (e: Exception) {
                        null
                    }
                }
            }
            .stateIn(
                scope = RepositoryCoroutineScope.scope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )
    }

    private val categoriesStateFlow: StateFlow<List<CategoryItem>> by lazy {
        database.reference("categories")
            .valueEvents
            .map { snapshot ->
                snapshot.children.mapNotNull { child ->
                    try {
                        CategoryItem(
                            id = child.child("id").value() ?: child.key ?: "",
                            name = child.child("name").value() ?: "",
                            imageUrl = child.child("imageUrl").value() ?: ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
            }
            .stateIn(
                scope = RepositoryCoroutineScope.scope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )
    }

    private val bannersStateFlow: StateFlow<List<String>> by lazy {
        database.reference("banners")
            .valueEvents
            .map { snapshot ->
                snapshot.children.mapNotNull { child ->
                    child.value() as? String
                }
            }
            .stateIn(
                scope = RepositoryCoroutineScope.scope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )
    }

    private val deliveryFeeStateFlow: StateFlow<Int> by lazy {
        database.reference("products").child("delivery")
            .valueEvents
            .map { snapshot ->
                try {
                    val longValue = snapshot.value<Long?>()
                    if (longValue != null) return@map longValue.toInt()
                    val intValue = snapshot.value<Int?>()
                    if (intValue != null) return@map intValue
                    val doubleValue = snapshot.value<Double?>()
                    if (doubleValue != null) return@map doubleValue.toInt()
                    0
                } catch (e: Exception) {
                    0
                }
            }
            .stateIn(
                scope = RepositoryCoroutineScope.scope,
                started = SharingStarted.Eagerly,
                initialValue = 0
            )
    }

    fun getProductsFlow(): StateFlow<List<ProductItem>> = productsStateFlow
    fun getCategoriesFlow(): StateFlow<List<CategoryItem>> = categoriesStateFlow
    fun getBannersFlow(): StateFlow<List<String>> = bannersStateFlow
    fun getAdBannerImageUrlFlow(): StateFlow<List<String>> = getAdBannerImageUrlFlow
    fun getDeliveryFeeFlow(): StateFlow<Int> = deliveryFeeStateFlow

    suspend fun loginUser(email: String, pass: String): Result<String> {
        return try {
            val authResult = Firebase.auth.signInWithEmailAndPassword(email, pass)
            val uid = authResult.user?.uid ?: throw Exception("فشل الحصول على معرف المستخدم")
            Result.success(uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUpUser(name: String, email: String, pass: String): Result<String> {
        return try {
            val authResult = Firebase.auth.createUserWithEmailAndPassword(email, pass)
            val uid = authResult.user?.uid ?: throw Exception("فشل إنشاء الحساب")

            val newUser = UserItem(
                id = uid,
                name = name,
                email = email,
                image = ""
            )
            saveUserData(newUser)

            Result.success(uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getLatestOrderFlow(userId: String): StateFlow<Map<String, Any?>?> {
        return database.reference("orders")
            .valueEvents
            .map { snapshot ->
                try {
                    val ordersMap = snapshot.value as? Map<*, *>
                    var latestOrder: Map<String, Any?>? = null
                    var latestTimestamp: Long = 0L

                    ordersMap?.values?.forEach { orderValue ->
                        val orderData = orderValue as? Map<*, *>
                        if (orderData != null) {
                            val orderUserId = orderData["userId"]?.toString() ?: orderData["uid"]?.toString() ?: ""
                            if (orderUserId == userId) {
                                val timestamp = (orderData["createdAt"] as? Number)?.toLong() ?: 0L
                                if (timestamp >= latestTimestamp) {
                                    latestTimestamp = timestamp
                                    latestOrder = orderData.entries.associate { it.key.toString() to it.value }
                                }
                            }
                        }
                    }
                    latestOrder
                } catch (e: Exception) {
                    null
                }
            }
            .stateIn(
                scope = RepositoryCoroutineScope.scope,
                started = SharingStarted.Eagerly,
                initialValue = null
            )
    }

    fun getCartFlow(userId: String): Flow<List<CartItemState>> {
        return database.reference("users")
            .child(userId)
            .child("cart")
            .valueEvents
            .map { cartSnapshot ->
                cartSnapshot.children.mapNotNull { cartItem ->
                    try {
                        val productNode = cartItem.child("product")
                        if (!productNode.exists) return@mapNotNull null

                        val imageUrls = mutableListOf<String>()
                        val imagesNode = productNode.child("imageUrls")
                        imagesNode.children.forEach { imageNode ->
                            imageNode.value<String?>()?.takeIf { it.isNotBlank() }?.let { imageUrls.add(it) }
                        }

                        if (imageUrls.isEmpty()) {
                            productNode.child("imageUrl").value<String?>()?.takeIf { it.isNotBlank() }?.let { imageUrls.add(it) }
                        }

                        val productId = productNode.child("id").value<String?>()?.takeIf { it.isNotBlank() } ?: cartItem.key.orEmpty()
                        val name = productNode.child("name").value<String?>().orEmpty()

                        val priceNode = productNode.child("price")
                        val price = priceNode.value<Double?>()
                            ?: priceNode.value<Long?>()?.toDouble()
                            ?: priceNode.value<Int?>()?.toDouble() ?: 0.0

                        val oldPriceNode = productNode.child("oldPrice")
                        val oldPrice = oldPriceNode.value<Double?>()
                            ?: oldPriceNode.value<Long?>()?.toDouble()
                            ?: oldPriceNode.value<Int?>()?.toDouble()

                        val description = productNode.child("description").value<String?>().orEmpty()
                        val categoryName = productNode.child("categoryName").value<String?>().orEmpty()
                        val stockNote = productNode.child("stockNote").value<String?>()
                        val video = productNode.child("video").value<String?>()
                        val isWeightBased = productNode.child("isWeightBased").value<Boolean?>() ?: false

                        val product = ProductItem(
                            id = productId,
                            name = name,
                            price = price,
                            oldPrice = oldPrice,
                            description = description,
                            categoryName = categoryName,
                            isWeightBased = isWeightBased,
                            stockNote = stockNote,
                            imageUrls = imageUrls,
                            video = video
                        )

                        val quantityNode = cartItem.child("quantity")
                        val quantity = quantityNode.value<Int?>()
                            ?: quantityNode.value<Long?>()?.toInt() ?: 1

                        CartItemState(product = product, quantity = quantity.coerceAtLeast(1))
                    } catch (e: Exception) {
                        null
                    }
                }
            }
    }

    suspend fun updateCartItem(userId: String, product: ProductItem, quantity: Int) {
        val cartRef = database.reference("users").child(userId).child("cart").child(product.id)
        if (quantity <= 0) {
            cartRef.removeValue()
        } else {
            cartRef.setValue(mapOf("product" to product, "quantity" to quantity))
        }
    }

    suspend fun clearCart(userId: String) {
        database.reference("users").child(userId).child("cart").removeValue()
    }

    suspend fun saveUserData(user: UserItem) {
        val userRef = Firebase.database.reference("users").child(user.id)
        userRef.updateChildren(
            mapOf(
                "id" to user.id,
                "name" to user.name,
                "email" to user.email,
                "image" to user.image
            )
        )
    }

    suspend fun saveDeliveryApplicant(applicantData: Map<String, Any>) {
        try {
            val uid = applicantData["uid"] as? String ?: return
            val userRef = Firebase.database.reference("delivery_applicants").child(uid)
            userRef.setValue(applicantData)
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun checkIfDeliveryExists(
        phone: String,
        fullName: String
    ): Boolean {

        val inputPhone = phone.trim()
        val inputName = fullName.trim()

        if (inputPhone.isBlank() && inputName.isBlank()) {
            return false
        }

        val snapshot = Firebase.database
            .reference("delivery_applicants")
            .valueEvents
            .first()

        return snapshot.children.any { applicant ->

            val dbPhone = applicant.child("phone").value as? String
            val dbName = applicant.child("fullName").value as? String

            val phoneExists = inputPhone.isNotBlank() &&
                    dbPhone?.trim() == inputPhone

            val nameExists = inputName.isNotBlank() &&
                    dbName?.trim()?.equals(
                        inputName,
                        ignoreCase = true
                    ) == true

            phoneExists || nameExists
        }
    }

    fun getUserCompletedOrdersStatsFlow(
        userId: String
    ): StateFlow<Pair<Int, Double>> {

        return userOrdersStatsCache.getOrPut(userId) {
            database.reference("orders")
                .valueEvents
                .map { snapshot ->

                    var completedCount = 0
                    var totalSpent = 0.0

                    snapshot.children.forEach { order ->

                        try {
                            val orderUserId =
                                order.child("userId").value<String?>()
                                    ?: order.child("uid").value<String?>()
                                    ?: ""

                            if (orderUserId != userId) {
                                return@forEach
                            }

                            val status = (
                                    order.child("status").value<String?>()
                                        ?: ""
                                    ).trim().lowercase()

                            val isCompleted =
                                status.contains("مكتمل") ||
                                        status.contains("complete") ||
                                        status.contains("delivered") ||
                                        status.contains("تم التسليم") ||
                                        status.contains("تم التوصيل") ||
                                        status == "success" ||
                                        status == "3"

                            if (isCompleted) {
                                completedCount++

                                val amount =
                                    order.child("totalAmount")
                                        .value<Double?>()
                                        ?: order.child("totalPrice")
                                            .value<Double?>()
                                        ?: order.child("total")
                                            .value<Double?>()
                                        ?: order.child("totalAmount")
                                            .value<Long?>()?.toDouble()
                                        ?: order.child("totalAmount")
                                            .value<Int?>()?.toDouble()
                                        ?: order.child("totalPrice")
                                            .value<Long?>()?.toDouble()
                                        ?: order.child("totalPrice")
                                            .value<Int?>()?.toDouble()
                                        ?: order.child("total")
                                            .value<Long?>()?.toDouble()
                                        ?: order.child("total")
                                            .value<Int?>()?.toDouble()
                                        ?: 0.0

                                totalSpent += amount
                            }

                        } catch (e: Exception) {
                            println(
                                "Order Stats Error: ${e.message}"
                            )
                        }
                    }

                    Pair(completedCount, totalSpent)
                }
                .stateIn(
                    scope = RepositoryCoroutineScope.scope,
                    started = SharingStarted.Eagerly,
                    initialValue = Pair(0, 0.0)
                )
        }
    }

    fun getFavoritesFlow(userId: String): StateFlow<List<ProductItem>> {
        return favoritesCache.getOrPut(userId) {
            database.reference("users")
                .child(userId)
                .child("favorites")
                .valueEvents
                .map { snapshot ->
                    snapshot.children.mapNotNull { child ->
                        try {
                            child.value<ProductItem>()
                        } catch (e: Exception) {
                            null
                        }
                    }
                }
                .stateIn(
                    scope = RepositoryCoroutineScope.scope,
                    started = SharingStarted.Eagerly,
                    initialValue = emptyList()
                )
        }
    }

    suspend fun toggleFavorite(userId: String, product: ProductItem, isFavorite: Boolean) {
        val favRef = database.reference("users").child(userId).child("favorites").child(product.id)
        if (isFavorite) {
            favRef.setValue(product)
        } else {
            favRef.removeValue()
        }
    }

    val getAdBannerImageUrlFlow: StateFlow<List<String>> by lazy {
        database.reference("adBanner")
            .valueEvents
            .map { snapshot ->
                snapshot.children.mapNotNull { child ->
                    child.value() as? String
                }
            }
            .stateIn(
                scope = RepositoryCoroutineScope.scope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )
    }

    fun getAllOrdersFlow(userId: String): StateFlow<List<Map<String, Any?>>> {
        return database.reference("orders")
            .valueEvents
            .map { snapshot ->
                try {
                    val ordersMap = snapshot.value as? Map<*, *>
                    val userOrdersList = mutableListOf<Map<String, Any?>>()

                    ordersMap?.values?.forEach { orderValue ->
                        val orderData = orderValue as? Map<*, *>
                        if (orderData != null) {
                            val orderUserId = orderData["userId"]?.toString() ?: orderData["uid"]?.toString() ?: ""
                            if (orderUserId == userId) {
                                val mappedOrder = orderData.entries.associate { it.key.toString() to it.value }
                                userOrdersList.add(mappedOrder)
                            }
                        }
                    }
                    userOrdersList.sortedByDescending {
                        (it["createdAt"] as? Number)?.toLong() ?: 0L
                    }
                } catch (e: Exception) {
                    emptyList()
                }
            }
            .stateIn(
                scope = RepositoryCoroutineScope.scope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )
    }

    suspend fun saveUserFcmToken(userId: String) {
        try {
            val token = Firebase.messaging.getToken()

            if (!token.isNullOrBlank()) {
                Firebase.database
                    .reference("users")
                    .child(userId)
                    .child("fcmToken")
                    .setValue(token)

                Firebase.messaging.subscribeToTopic("all_users")
            }
        } catch (e: Exception) {
            println("FCM Token Error: ${e.message}")
        }
    }

    fun getUserByIdFlow(userId: String): StateFlow<UserItem?> {
        return userProfileCache.getOrPut(userId) {
            database.reference("users").child(userId)
                .valueEvents
                .map { snapshot ->
                    if (snapshot.exists) {
                        try {
                            UserItem(
                                id = snapshot.child("id").value() ?: snapshot.key ?: "",
                                name = snapshot.child("name").value() ?: "",
                                email = snapshot.child("email").value() ?: "",
                                image = snapshot.child("image").value() ?: ""
                            )
                        } catch (e: Exception) {
                            null
                        }
                    } else {
                        null
                    }
                }
                .stateIn(
                    scope = RepositoryCoroutineScope.scope,
                    started = SharingStarted.Eagerly,
                    initialValue = null
                )
        }
    }

    internal object RepositoryCoroutineScope {
        val scope = CoroutineScope(
            SupervisorJob() + Dispatchers.Default
        )
    }

    object FirebaseRepositoryProvider {
        val instance: FirebaseRepository by lazy {
            FirebaseRepository()
        }
    }
}

data class UserItem(
    val id: String,
    val name: String,
    val email: String,
    val image: String = ""
)