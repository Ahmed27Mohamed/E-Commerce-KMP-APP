expect suspend fun encodeImageToBase64(uri: String): String
expect fun openLink(url: String)
expect fun openLinkWithGift(url: String, gift: String)
expect suspend fun pickImageFile(): String?
expect fun getCurrentDateTime(): String
expect fun copyToClipboard(text: String)
expect suspend fun isOnline(): Boolean
expect fun addDaysToDate(date: String, days: Int): String
data class AddressModel(
    val governorate: String,
    val detailedAddress: String
)
expect suspend fun fetchDeviceLocationAndAddress(): AddressModel?
@Composable
expect fun RequestAppPermissions(onResult: (Boolean) -> Unit)
@Composable
expect fun SetStatusBarColor(
    statusBarColor: Color = Color.Transparent,
    useDarkIcons: Boolean = true
)
