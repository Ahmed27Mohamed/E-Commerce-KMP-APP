class CloudflarePaymobSessionCreator(
    private val workerBaseUrl: String = "",
    private val httpClient: HttpClient = HttpClient(),
    private val firebaseIdTokenProvider: suspend () -> String? = {
        Firebase.auth.currentUser?.getIdToken(false)
    }
) : OnlinePaymentSessionCreator {

    override val isConfigured: Boolean
        get() = workerBaseUrl.startsWith("https://") && workerBaseUrl.contains("")

    override suspend fun createCheckoutUrl(
        orderId: String,
        amountCents: Long,
        paymentMethod: String,
        customerName: String,
        customerPhone: String,
        customerEmail: String?
    ): String? {
        require(paymentMethod == "card" || paymentMethod == "wallet") {
            "Unsupported online payment method"
        }
        require(orderId.matches(Regex("[A-Za-z0-9_-]{1,128}"))) {
            "Invalid order ID"
        }

        val idToken = firebaseIdTokenProvider()?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("يجب تسجيل الدخول من جديد قبل الدفع الإلكتروني.")

        val payload = """{"orderId":"${escapeJson(orderId)}","paymentMethod":"$paymentMethod"}"""
        val response = httpClient.post("${workerBaseUrl.trimEnd('/')}/create-checkout") {
            header(HttpHeaders.Authorization, "Bearer $idToken")
            contentType(ContentType.Application.Json)
            setBody(payload)
        }

        val responseText = response.bodyAsText()
        if (response.status.value !in 200..299) {
            val errorCode = runCatching {
                Json.parseToJsonElement(responseText).jsonObject["error"]?.jsonPrimitive?.content
            }.getOrNull() ?: "HTTP_${response.status.value}"
            throw IllegalStateException("فشل إنشاء جلسة الدفع ($errorCode).")
        }

        val checkoutUrl = runCatching {
            Json.parseToJsonElement(responseText)
                .jsonObject["checkoutUrl"]
                ?.jsonPrimitive
                ?.content
        }.getOrNull() ?: return null

        return checkoutUrl.takeIf {
            it.startsWith("https://eg.checkout.paymob.com/")
        }
    }

    private fun escapeJson(value: String): String = buildString(value.length) {
        value.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (char.code < 0x20) append(" ") else append(char)
            }
        }
    }
}