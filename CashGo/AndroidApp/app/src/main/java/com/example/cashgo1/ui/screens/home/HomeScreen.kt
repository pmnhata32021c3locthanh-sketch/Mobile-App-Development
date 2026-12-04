
package com.example.cashgo1.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashgo1.data.AffiliateService
import com.example.cashgo1.data.FirebaseRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import java.text.NumberFormat
import java.util.Locale

private val HomeBlue = Color(0xFF0879F9)
private val HomeGreen = Color(0xFF16A05D)
private val HomeGray = Color(0xFFF5F7FA)
private val HomeLightBlue = Color(0xFFEAF3FF)

@Composable
fun HomeScreen(
    onProfileClick: () -> Unit = {},
    onOrdersClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onAffiliateHistoryClick: () -> Unit = {}
) {

    // DU LIEU CHUYEN DOI LINK

    var productLink by remember {
        mutableStateOf("")
    }

    var affiliateLink by remember {
        mutableStateOf("")
    }

    var platformName by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var copied by remember {
        mutableStateOf(false)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    // DU LIEU DON HANG MO PHONG

    var demoProductName by remember {
        mutableStateOf("")
    }

    var demoPrice by remember {
        mutableStateOf("")
    }

    var demoError by remember {
        mutableStateOf("")
    }

    var demoSuccess by remember {
        mutableStateOf("")
    }

    var isCreatingOrder by remember {
        mutableStateOf(false)
    }

    var orderCreated by remember {
        mutableStateOf(false)
    }

    // DU LIEU FIREBASE

    var totalCashback by remember {
        mutableStateOf<Long?>(null)
    }

    var recentOrder by remember {
        mutableStateOf<DocumentSnapshot?>(null)
    }

    var ordersLoading by remember {
        mutableStateOf(true)
    }

    var walletError by remember {
        mutableStateOf(false)
    }

    var ordersError by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    val clipboardManager =
        LocalClipboardManager.current

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    var currentUid by remember {
        mutableStateOf(auth.currentUser?.uid)
    }

    val priceValue =
        demoPrice.toLongOrNull() ?: 0L

    val cashbackRate = 5L

    val estimatedCashback =
        if (priceValue in 1000L..100000000L) {
            priceValue * cashbackRate / 100L
        } else {
            0L
        }

    val isBusy = isSaving || isCreatingOrder

    // RESET DON HANG MO PHONG

    fun resetDemoOrder() {

        demoProductName = ""
        demoPrice = ""
        demoError = ""
        demoSuccess = ""
        orderCreated = false
    }

    // RESET KET QUA CHUYEN DOI

    fun resetAffiliateResult() {

        affiliateLink = ""
        platformName = ""
        errorMessage = ""
        copied = false

        resetDemoOrder()
    }

    // THEO DOI TRANG THAI DANG NHAP

    DisposableEffect(auth) {

        val authListener =
            FirebaseAuth.AuthStateListener {

                currentUid = it.currentUser?.uid
            }

        auth.addAuthStateListener(authListener)

        onDispose {

            auth.removeAuthStateListener(
                authListener
            )
        }
    }

    // DONG BO VI VA DON HANG MO PHONG

    DisposableEffect(currentUid) {

        totalCashback = null
        recentOrder = null

        walletError = false
        ordersError = false
        ordersLoading = true

        resetAffiliateResult()
        productLink = ""

        val uid = currentUid

        val walletListener =
            if (uid == null) {

                totalCashback = 0L
                null

            } else {

                runCatching {

                    FirebaseRepository.observeDemoWallet(

                        onResult = { snapshot ->

                            walletError = false

                            totalCashback =
                                snapshot
                                    ?.getLong("totalCashback")
                                    ?: 0L
                        },

                        onError = {

                            walletError = true
                        }
                    )

                }.getOrElse {

                    walletError = true
                    null
                }
            }

        val ordersListener =
            if (uid == null) {

                ordersLoading = false
                null

            } else {

                runCatching {

                    FirebaseRepository.observeDemoOrders(

                        onResult = { orders ->

                            ordersLoading = false
                            ordersError = false

                            recentOrder =
                                orders.maxByOrNull {

                                    it.getTimestamp(
                                        "createdAt"
                                    )?.toDate()?.time
                                        ?: Long.MIN_VALUE
                                }
                        },

                        onError = {

                            ordersError = true
                            ordersLoading = false
                        }
                    )

                }.getOrElse {

                    ordersError = true
                    ordersLoading = false
                    null
                }
            }

        onDispose {

            walletListener?.remove()
            ordersListener?.remove()
        }
    }

    // GIAO DIEN CHINH

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(horizontal = 20.dp)
        ) {

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            // HEADER

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "CashGo",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = HomeBlue
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = "Mua sắm thông minh, hoàn tiền mỗi ngày",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            HomeLightBlue,
                            RoundedCornerShape(50)
                        )
                        .clickable {
                            onProfileClick()
                        },

                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text = "👤",
                        fontSize = 22.sp
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "Chế độ mô phỏng - Không có tiền thật",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = HomeBlue
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            // THE TONG TIEN HOAN

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        HomeBlue,
                        RoundedCornerShape(18.dp)
                    )
                    .padding(20.dp)
            ) {

                Text(
                    text = "Tổng tiền đã hoàn (Demo)",
                    fontSize = 14.sp,
                    color = Color.White.copy(
                        alpha = 0.85f
                    )
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text(
                    text = when {

                        walletError ->
                            "Không tải được dữ liệu"

                        totalCashback == null ->
                            "Đang tải..."

                        else ->
                            formatHomeMoney(
                                totalCashback ?: 0L
                            )
                    },

                    fontSize = if (walletError) {
                        18.sp
                    } else {
                        30.sp
                    },

                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onWalletClick()
                        },

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "Xem ví tiền",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )

                    Text(
                        text = "→",
                        fontSize = 22.sp,
                        color = Color.White
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(26.dp)
            )

            // KIEM TRA HOAN TIEN

            Text(
                text = "Kiểm tra hoàn tiền",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF222222)
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "Dán link sản phẩm Shopee hoặc TikTok Shop",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // O NHAP LINK SAN PHAM

            OutlinedTextField(

                value = productLink,

                onValueChange = {

                    productLink = it

                    resetAffiliateResult()
                },

                modifier = Modifier.fillMaxWidth(),

                placeholder = {

                    Text(
                        text = "Dán link sản phẩm...",
                        fontSize = 13.sp
                    )
                },

                leadingIcon = {

                    Text(
                        text = "🔗",
                        fontSize = 20.sp
                    )
                },

                trailingIcon = {

                    TextButton(

                        onClick = {

                            val pastedText =
                                clipboardManager
                                    .getText()
                                    ?.text

                            if (
                                !pastedText.isNullOrBlank()
                            ) {

                                productLink =
                                    pastedText.trim()

                                resetAffiliateResult()

                            } else {

                                errorMessage =
                                    "Clipboard không có link"
                            }
                        },

                        enabled = !isBusy
                    ) {

                        Text(
                            text = "Dán",
                            color = HomeBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },

                enabled = !isBusy,

                singleLine = true,

                shape = RoundedCornerShape(12.dp)
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // NUT CHUYEN DOI LINK AFFILIATE

            Button(

                onClick = {

                    val link = productLink.trim()

                    resetAffiliateResult()

                    if (currentUid == null) {

                        errorMessage =
                            "Bạn chưa đăng nhập"

                    } else if (link.isBlank()) {

                        errorMessage =
                            "Vui lòng nhập link sản phẩm"

                    } else {

                        val platform =
                            AffiliateService
                                .detectPlatform(link)

                        if (
                            platform != "Shopee" &&
                            platform != "TikTok"
                        ) {

                            errorMessage =
                                "Link không hợp lệ. " +
                                        "Chỉ hỗ trợ Shopee và TikTok Shop."

                        } else {

                            isSaving = true

                            scope.launch {

                                try {

                                    val convertedLink =
                                        AffiliateService
                                            .convertLink(link)

                                    FirebaseRepository
                                        .saveAffiliateLink(

                                            originalLink = link,

                                            affiliateLink =
                                                convertedLink,

                                            platform = platform
                                        )

                                    platformName = platform

                                    affiliateLink =
                                        convertedLink

                                } catch (
                                    e: CancellationException
                                ) {

                                    throw e

                                } catch (e: Exception) {

                                    errorMessage =
                                        "Chuyển đổi thất bại: " +
                                                "${e.message}"

                                } finally {

                                    isSaving = false
                                }
                            }
                        }
                    }
                },

                enabled = !isBusy,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeBlue
                )
            ) {

                Text(
                    text = if (isSaving) {
                        "Đang chuyển đổi..."
                    } else {
                        "Kiểm tra hoàn tiền"
                    },

                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // THONG BAO LINK LOI

            if (errorMessage.isNotEmpty()) {

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFFFFEEEE),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(12.dp)
                ) {

                    Text(
                        text = errorMessage,
                        fontSize = 13.sp,
                        color = Color.Red
                    )
                }
            }

            // KET QUA CHUYEN DOI LINK

            if (affiliateLink.isNotEmpty()) {

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            HomeLightBlue,
                            RoundedCornerShape(14.dp)
                        )
                        .padding(16.dp)
                ) {

                    Text(
                        text = "✓ Chuyển đổi thành công (Demo)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = HomeGreen
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "Nền tảng: $platformName",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "Link Affiliate mô phỏng:",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(12.dp)
                    ) {

                        Text(
                            text = affiliateLink,
                            fontSize = 13.sp,
                            color = HomeBlue
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Button(

                        onClick = {

                            clipboardManager.setText(
                                AnnotatedString(
                                    affiliateLink
                                )
                            )

                            copied = true
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),

                        shape = RoundedCornerShape(10.dp),

                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = HomeBlue
                            )
                    ) {

                        Text(
                            text = if (copied) {
                                "✓ Đã sao chép"
                            } else {
                                "Sao chép link AFF"
                            },

                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "✓ Đã lưu lịch sử chuyển đổi",
                        fontSize = 12.sp,
                        color = HomeGreen
                    )

                    Spacer(
                        modifier = Modifier.height(5.dp)
                    )

                    Text(
                        text = "Link demo, chưa phát sinh hoa hồng thật.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    HorizontalDivider(
                        color = Color(0xFFD2DEEB)
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // FORM TAO DON HANG MO PHONG

                    Text(
                        text = "Thông tin đơn hàng mô phỏng",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222)
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    OutlinedTextField(

                        value = demoProductName,

                        onValueChange = {

                            demoProductName =
                                it.take(150)

                            demoError = ""
                        },

                        label = {

                            Text("Tên sản phẩm demo")
                        },

                        placeholder = {

                            Text("Ví dụ: Áo thun Shopee")
                        },

                        enabled =
                            !isBusy && !orderCreated,

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedTextField(

                        value = demoPrice,

                        onValueChange = {

                            demoPrice = it
                                .filter { char ->
                                    char in '0'..'9'
                                }
                                .take(9)

                            demoError = ""
                        },

                        label = {

                            Text("Giá sản phẩm giả lập (đ)")
                        },

                        placeholder = {

                            Text("Ví dụ: 300000")
                        },

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Number
                            ),

                        enabled =
                            !isBusy && !orderCreated,

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // TINH TIEN HOAN DU KIEN

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(14.dp)
                    ) {

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            Text(
                                text = "Tỷ lệ hoàn tiền demo",
                                fontSize = 14.sp
                            )

                            Text(
                                text = "$cashbackRate%",
                                fontSize = 14.sp,
                                color = HomeBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.SpaceBetween,

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = "Tiền hoàn dự kiến",
                                fontSize = 14.sp
                            )

                            Text(
                                text = formatHomeMoney(
                                    estimatedCashback
                                ),

                                fontSize = 20.sp,
                                color = HomeGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    // THONG BAO LOI TAO DON

                    if (demoError.isNotEmpty()) {

                        Text(
                            text = demoError,
                            fontSize = 13.sp,
                            color = Color.Red
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )
                    }

                    // NUT TAO DON HANG

                    Button(

                        onClick = {

                            demoError = ""
                            demoSuccess = ""

                            val name =
                                demoProductName.trim()

                            val link =
                                productLink.trim()

                            val platform =
                                platformName

                            val amount =
                                demoPrice.toLongOrNull()

                            when {

                                currentUid == null -> {

                                    demoError =
                                        "Bạn chưa đăng nhập"
                                }

                                name.isBlank() -> {

                                    demoError =
                                        "Vui lòng nhập tên sản phẩm"
                                }

                                amount == null -> {

                                    demoError =
                                        "Vui lòng nhập giá sản phẩm"
                                }

                                amount !in
                                        1000L..100000000L -> {

                                    demoError =
                                        "Giá sản phẩm phải từ " +
                                                "1.000đ đến 100.000.000đ"
                                }

                                affiliateLink.isBlank() -> {

                                    demoError =
                                        "Vui lòng chuyển đổi link trước"
                                }

                                platform != "Shopee" &&
                                        platform != "TikTok" -> {

                                    demoError =
                                        "Nền tảng không hợp lệ"
                                }

                                else -> {

                                    isCreatingOrder = true

                                    scope.launch {

                                        try {

                                            FirebaseRepository
                                                .createDemoOrder(

                                                    productName =
                                                        name,

                                                    productLink =
                                                        link,

                                                    platform =
                                                        platform,

                                                    price =
                                                        amount
                                                )

                                            orderCreated = true

                                            demoSuccess =
                                                "✓ Đã tạo đơn hàng " +
                                                        "mô phỏng thành công"

                                        } catch (
                                            e: CancellationException
                                        ) {

                                            throw e

                                        } catch (
                                            e: Exception
                                        ) {

                                            demoError =
                                                "Tạo đơn hàng thất bại: " +
                                                        "${e.message}"

                                        } finally {

                                            isCreatingOrder = false
                                        }
                                    }
                                }
                            }
                        },

                        enabled =
                            !isBusy && !orderCreated,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),

                        shape = RoundedCornerShape(10.dp),

                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = HomeGreen
                            )
                    ) {

                        Text(
                            text = when {

                                isCreatingOrder ->
                                    "Đang tạo đơn hàng..."

                                orderCreated ->
                                    "✓ Đã tạo đơn hàng"

                                else ->
                                    "Tạo đơn hàng mô phỏng"
                            },

                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // THONG BAO TAO DON THANH CONG

                    if (
                        orderCreated &&
                        demoSuccess.isNotEmpty()
                    ) {

                        Spacer(
                            modifier = Modifier.height(14.dp)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Color(0xFFE2F5E9),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(14.dp)
                        ) {

                            Text(
                                text = demoSuccess,
                                fontSize = 14.sp,
                                color = HomeGreen,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                text = "Trạng thái: Chờ duyệt",
                                fontSize = 13.sp,
                                color = Color(0xFFE69500)
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Text(
                                text = "Tiền hoàn đang chờ: " +
                                        formatHomeMoney(
                                            estimatedCashback
                                        ),

                                fontSize = 13.sp,
                                color = HomeGreen
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Button(

                                onClick = onOrdersClick,

                                modifier =
                                    Modifier.fillMaxWidth(),

                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor =
                                            HomeGreen
                                    )
                            ) {

                                Text(
                                    text = "Xem đơn hàng",
                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Button(

                                onClick = {

                                    resetDemoOrder()
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor =
                                            HomeBlue
                                    )
                            ) {

                                Text(
                                    text = "Tạo đơn demo khác",
                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "Đây là giao dịch mô phỏng, " +
                                "không phát sinh đơn hàng hoặc tiền thật.",

                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            // LICH SU CHUYEN DOI LINK

            Button(

                onClick = onAffiliateHistoryClick,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),

                shape = RoundedCornerShape(12.dp),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = HomeLightBlue,
                        contentColor = HomeBlue
                    )
            ) {

                Text(
                    text = "🕒 Xem lịch sử chuyển đổi link",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(26.dp)
            )

            // NEN TANG MUA SAM

            Text(
                text = "Nền tảng mua sắm",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF222222)
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                ShoppingPlatform(
                    name = "Shopee",
                    icon = "🛍️",
                    modifier = Modifier.weight(1f)
                )

                ShoppingPlatform(
                    name = "TikTok Shop",
                    icon = "🎵",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(
                modifier = Modifier.height(26.dp)
            )

            // DON HANG GAN DAY

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Đơn hàng gần đây (Demo)",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF222222)
                )

                Text(
                    text = "Xem tất cả",
                    fontSize = 13.sp,
                    color = HomeBlue,

                    modifier = Modifier.clickable {

                        onOrdersClick()
                    }
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // HIEN THI DON HANG GAN DAY

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        HomeGray,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable {

                        onOrdersClick()
                    }
                    .padding(16.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = if (
                            recentOrder
                                ?.getString("platform")
                            == "TikTok"
                        ) {
                            "🎵"
                        } else {
                            "🛍️"
                        },

                        fontSize = 28.sp
                    )

                    Spacer(
                        modifier = Modifier.width(12.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = when {

                                ordersError ->
                                    "Không tải được đơn hàng"

                                ordersLoading ->
                                    "Đang tải..."

                                recentOrder == null ->
                                    "Chưa có đơn hàng"

                                else ->
                                    recentOrder
                                        ?.getString(
                                            "productName"
                                        ) ?: "Đơn hàng"
                            },

                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(5.dp)
                        )

                        val status =
                            recentOrder?.getString(
                                "status"
                            )

                        if (
                            !ordersError &&
                            !ordersLoading &&
                            recentOrder != null
                        ) {

                            Text(
                                text = when (status) {

                                    "pending" ->
                                        "Đang xử lý (Demo)"

                                    "approved" ->
                                        "Thành công (Demo)"

                                    "cancelled",
                                    "canceled",
                                    "rejected" ->
                                        "Đã hủy"

                                    else ->
                                        "Chưa xác định"
                                },

                                fontSize = 12.sp,

                                color = when (status) {

                                    "pending" ->
                                        Color(0xFFE69500)

                                    "approved" ->
                                        HomeGreen

                                    "cancelled",
                                    "canceled",
                                    "rejected" ->
                                        Color.Red

                                    else ->
                                        Color.Gray
                                }
                            )
                        }
                    }

                    if (
                        !ordersError &&
                        !ordersLoading &&
                        recentOrder != null
                    ) {

                        val cashback =
                            recentOrder
                                ?.getLong("cashback")
                                ?: 0L

                        Text(
                            text = "+" +
                                    formatHomeMoney(cashback),

                            fontSize = 13.sp,
                            color = HomeGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )
        }

        // THANH DIEU HUONG PHIA DUOI

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(
                    1.dp,
                    Color(0xFFF0F0F0)
                )
                .padding(vertical = 12.dp),

            horizontalArrangement =
                Arrangement.SpaceAround,

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            BottomItem(
                icon = "🏠",
                label = "Trang chủ",
                selected = true,
                onClick = {}
            )

            BottomItem(
                icon = "📦",
                label = "Đơn hàng",
                onClick = onOrdersClick
            )

            BottomItem(
                icon = "💰",
                label = "Ví tiền",
                onClick = onWalletClick
            )

            BottomItem(
                icon = "👤",
                label = "Tài khoản",
                onClick = onProfileClick
            )
        }
    }
}

// GIAO DIEN NEN TANG MUA SAM

@Composable
fun ShoppingPlatform(
    name: String,
    icon: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .background(
                HomeGray,
                RoundedCornerShape(12.dp)
            )
            .padding(16.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = icon,
            fontSize = 30.sp
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = name,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )
    }
}

// ITEM THANH DIEU HUONG

@Composable
fun BottomItem(
    icon: String,
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier.clickable {

            onClick()
        },

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = icon,
            fontSize = 20.sp
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = label,
            fontSize = 11.sp,

            color = if (selected) {
                HomeBlue
            } else {
                Color.Gray
            },

            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}

// DINH DANG TIEN VIET NAM

private fun formatHomeMoney(
    value: Long
): String {

    return NumberFormat
        .getIntegerInstance(
            Locale("vi", "VN")
        )
        .format(value) + " đ"
}
