
package com.example.cashgo1.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashgo1.data.FirebaseRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import java.text.SimpleDateFormat
import java.text.NumberFormat
import java.util.Locale

private val OrdersBlue = Color(0xFF0879F9)
private val OrdersGreen = Color(0xFF16A05D)

private data class OrderItem(
    val id: String,
    val name: String,
    val date: String,
    val price: Long,
    val cashback: Long,
    val cashbackRate: Long,
    val status: String,
    val platform: String
)

@Composable
fun OrdersScreen(
    onHomeClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onOrderClick: (String) -> Unit = {}
) {

    var selectedTab by remember {
        mutableStateOf("Tất cả")
    }

    var searchText by remember {
        mutableStateOf("")
    }

    var orders by remember {
        mutableStateOf<List<OrderItem>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var actionError by remember {
        mutableStateOf("")
    }

    var successMessage by remember {
        mutableStateOf("")
    }

    var approvingId by remember {
        mutableStateOf<String?>(null)
    }

    val scope = rememberCoroutineScope()

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    var currentUid by remember {
        mutableStateOf(auth.currentUser?.uid)
    }

    DisposableEffect(auth) {

        val authListener = FirebaseAuth.AuthStateListener {
            currentUid = it.currentUser?.uid
        }

        auth.addAuthStateListener(authListener)

        onDispose {
            auth.removeAuthStateListener(authListener)
        }
    }

    val tabs = listOf(
        "Tất cả",
        "Đang xử lý",
        "Thành công",
        "Đã hủy"
    )

    // LAY DON HANG MO PHONG TU FIREBASE

    DisposableEffect(currentUid) {

        orders = emptyList()
        errorMessage = ""
        actionError = ""
        successMessage = ""
        isLoading = true

        val listener = if (currentUid == null) {

            errorMessage = "Bạn chưa đăng nhập"
            isLoading = false
            null

        } else {

            try {

                FirebaseRepository.observeDemoOrders(

                    onResult = { documents ->

                        orders = documents
                            .sortedByDescending {
                                it.getTimestamp("createdAt")
                                    ?.toDate()?.time ?: 0L
                            }
                            .map { doc ->

                                val date = doc
                                    .getTimestamp("createdAt")
                                    ?.toDate()

                                OrderItem(

                                    id = doc.id,

                                    name = doc.getString(
                                        "productName"
                                    ) ?: "Đơn hàng",

                                    date = date?.let {

                                        SimpleDateFormat(
                                            "dd/MM/yyyy - HH:mm",
                                            Locale.getDefault()
                                        ).format(it)

                                    } ?: "Chưa có ngày",

                                    price = doc.getLong(
                                        "price"
                                    ) ?: 0L,

                                    cashback = doc.getLong(
                                        "cashback"
                                    ) ?: 0L,

                                    cashbackRate = doc.getLong(
                                        "cashbackRate"
                                    ) ?: 5L,

                                    status = doc.getString(
                                        "status"
                                    ) ?: "unknown",

                                    platform = doc.getString(
                                        "platform"
                                    ) ?: "Không xác định"
                                )
                            }

                        errorMessage = ""
                        isLoading = false
                    },

                    onError = {

                        orders = emptyList()

                        errorMessage =
                            "Không thể tải đơn hàng mô phỏng"

                        isLoading = false
                    }
                )

            } catch (e: Exception) {

                errorMessage =
                    "Không thể tải đơn hàng: ${e.message}"

                isLoading = false
                null
            }
        }

        onDispose {
            listener?.remove()
        }
    }

    // TIM KIEM VA LOC DON HANG

    val filteredOrders = orders.filter { order ->

        val matchesTab = when (selectedTab) {

            "Đang xử lý" ->
                order.status == "pending"

            "Thành công" ->
                order.status == "approved"

            "Đã hủy" ->
                order.status in listOf(
                    "cancelled",
                    "canceled",
                    "rejected"
                )

            else -> true
        }

        val matchesSearch =
            order.name.contains(
                searchText,
                ignoreCase = true
            ) || order.platform.contains(
                searchText,
                ignoreCase = true
            )

        matchesTab && matchesSearch
    }

    // GIAO DIEN CHINH

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFD))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        // HEADER

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 22.dp,
                    bottom = 16.dp
                )
        ) {

            Text(
                text = "Đơn hàng của tôi",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF222222)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Theo dõi trạng thái và tiền hoàn của bạn",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Chế độ mô phỏng - Không có tiền thật",
                fontSize = 12.sp,
                color = OrdersBlue,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(18.dp))

            // THANH TIM KIEM

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(
                        Color(0xFFF5F7FA),
                        RoundedCornerShape(10.dp)
                    )
                    .border(
                        1.dp,
                        Color(0xFFE5EAF0),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 12.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "🔍",
                    fontSize = 17.sp
                )

                Spacer(modifier = Modifier.width(10.dp))

                BasicTextField(

                    value = searchText,

                    onValueChange = {
                        searchText = it
                    },

                    modifier = Modifier.weight(1f),

                    singleLine = true,

                    textStyle = TextStyle(
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    ),

                    decorationBox = { innerTextField ->

                        Box {

                            if (searchText.isEmpty()) {

                                Text(
                                    text = "Tìm kiếm đơn hàng...",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }

                            innerTextField()
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BO LOC TRANG THAI

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(
                    horizontal = 12.dp,
                    vertical = 12.dp
                ),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            tabs.forEach { tab ->

                val selected = selectedTab == tab

                Box(
                    modifier = Modifier
                        .background(
                            if (selected) OrdersBlue
                            else Color(0xFFF1F4F8),
                            RoundedCornerShape(20.dp)
                        )
                        .clickable {
                            selectedTab = tab
                        }
                        .padding(
                            horizontal = 10.dp,
                            vertical = 9.dp
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = tab,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected)
                            Color.White
                        else Color(0xFF666666)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // THONG BAO XAC NHAN THANH CONG

        if (successMessage.isNotEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .background(
                        Color(0xFFE8F8EF),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp)
            ) {

                Text(
                    text = successMessage,
                    color = OrdersGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // THONG BAO LOI

        if (actionError.isNotEmpty()) {

            Text(
                text = actionError,
                color = Color.Red,
                fontSize = 13.sp,
                modifier = Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 8.dp
                )
            )
        }

        // SO LUONG DON HANG

        Text(
            text = when {

                isLoading ->
                    "Đang tải..."

                errorMessage.isNotEmpty() ->
                    "Không thể lấy dữ liệu"

                else ->
                    "${filteredOrders.size} đơn hàng"
            },

            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF333333),

            modifier = Modifier.padding(
                horizontal = 20.dp,
                vertical = 6.dp
            )
        )

        // DANH SACH DON HANG

        LazyColumn(

            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),

            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 8.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            items(
                items = filteredOrders,
                key = { it.id }
            ) { order ->

                OrderCard(

                    order = order,

                    isApproving = approvingId == order.id,

                    canApprove = approvingId == null,

                    onApprove = {

                        if (approvingId == null) {

                            actionError = ""
                            successMessage = ""
                            approvingId = order.id

                            scope.launch {

                                try {

                                    FirebaseRepository
                                        .approveDemoOrder(
                                            order.id
                                        )

                                    successMessage =
                                        "✓ Đã cộng ${
                                            formatOrderMoney(
                                                order.cashback
                                            )
                                        } vào ví mô phỏng"

                                } catch (e: CancellationException) {

                                    throw e

                                } catch (e: Exception) {

                                    actionError =
                                        "Xác nhận thất bại: ${e.message}"

                                } finally {

                                    approvingId = null
                                }
                            }
                        }
                    }
                )
            }

            if (filteredOrders.isEmpty()) {

                item {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 45.dp),

                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = when {

                                    isLoading -> "⏳"

                                    errorMessage.isNotEmpty() ->
                                        "⚠️"

                                    else -> "📦"
                                },

                                fontSize = 42.sp
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Text(
                                text = when {

                                    isLoading ->
                                        "Đang tải đơn hàng..."

                                    errorMessage.isNotEmpty() ->
                                        errorMessage

                                    else ->
                                        "Không tìm thấy đơn hàng"
                                },

                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // THANH DIEU HUONG

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(
                    1.dp,
                    Color(0xFFF0F0F0)
                )
                .padding(vertical = 11.dp),

            horizontalArrangement =
                Arrangement.SpaceAround,

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            OrderBottomItem(
                icon = "🏠",
                label = "Trang chủ",
                onClick = onHomeClick
            )

            OrderBottomItem(
                icon = "📦",
                label = "Đơn hàng",
                selected = true,
                onClick = {}
            )

            OrderBottomItem(
                icon = "💰",
                label = "Ví tiền",
                onClick = onWalletClick
            )

            OrderBottomItem(
                icon = "👤",
                label = "Tài khoản",
                onClick = onProfileClick
            )
        }
    }
}

// GIAO DIEN TUNG DON HANG

@Composable
private fun OrderCard(
    order: OrderItem,
    isApproving: Boolean,
    canApprove: Boolean,
    onApprove: () -> Unit
) {

    val statusText = when (order.status) {

        "approved" -> "Thành công"

        "pending" -> "Đang xử lý"

        "cancelled",
        "canceled",
        "rejected" -> "Đã hủy"

        else -> "Chưa xác định"
    }

    val statusColor = when (order.status) {

        "approved" -> OrdersGreen

        "pending" -> Color(0xFFFF9800)

        "cancelled",
        "canceled",
        "rejected" -> Color(0xFFE05252)

        else -> Color.Gray
    }

    val platformIcon = when {

        order.platform.contains(
            "shopee",
            ignoreCase = true
        ) -> "🛍️"

        order.platform.contains(
            "tiktok",
            ignoreCase = true
        ) -> "🎵"

        else -> "📦"
    }

    val platformColor = if (
        order.platform == "Shopee"
    ) {
        Color(0xFFEE4D2D)
    } else {
        Color(0xFF222222)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(14.dp)
            )
            .border(
                1.dp,
                Color(0xFFEDF0F4),
                RoundedCornerShape(14.dp)
            )
            .padding(15.dp)
    ) {

        // NEN TANG VA TRANG THAI

        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween,

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = "$platformIcon ${order.platform}",
                fontSize = 14.sp,
                color = platformColor,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .background(
                        statusColor.copy(alpha = 0.12f),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(
                        horizontal = 9.dp,
                        vertical = 6.dp
                    )
            ) {

                Text(
                    text = statusText,
                    fontSize = 11.sp,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // THONG TIN SAN PHAM

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        Color(0xFFEAF3FF),
                        RoundedCornerShape(12.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = platformIcon,
                    fontSize = 26.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = order.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF222222)
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = order.date,
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Đơn hàng mô phỏng",
                    fontSize = 11.sp,
                    color = OrdersBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFF0F0F0))
        )

        Spacer(modifier = Modifier.height(12.dp))

        OrderMoneyRow(
            label = "Giá sản phẩm",
            value = formatOrderMoney(order.price)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OrderMoneyRow(
            label = "Tỷ lệ hoàn tiền",
            value = "${order.cashbackRate}%"
        )

        Spacer(modifier = Modifier.height(10.dp))

        OrderMoneyRow(
            label = if (order.status == "approved") {
                "Tiền hoàn đã nhận (Demo)"
            } else {
                "Tiền hoàn dự kiến"
            },

            value = "+" + formatOrderMoney(
                order.cashback
            ),

            highlight = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // XAC NHAN HOAN TIEN

        if (order.status == "pending") {

            Button(

                onClick = onApprove,

                enabled = canApprove && !isApproving,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),

                shape = RoundedCornerShape(10.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = OrdersGreen
                )
            ) {

                Text(
                    text = if (isApproving) {
                        "Đang xác nhận..."
                    } else {
                        "Xác nhận hoàn tiền demo"
                    },

                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // DON HANG DA HOAN TIEN

        if (order.status == "approved") {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFE8F8EF),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(12.dp),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "✓ Đã hoàn tiền vào ví mô phỏng",
                    fontSize = 13.sp,
                    color = OrdersGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// HIEN THI THONG TIN TIEN

@Composable
private fun OrderMoneyRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )

        Text(
            text = value,
            fontSize = if (highlight) 17.sp else 14.sp,

            color = if (highlight)
                OrdersGreen
            else Color(0xFF333333),

            fontWeight = FontWeight.Bold
        )
    }
}

// ITEM THANH DIEU HUONG

@Composable
private fun OrderBottomItem(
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

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = 11.sp,

            color = if (selected)
                OrdersBlue
            else Color.Gray,

            fontWeight = if (selected)
                FontWeight.Bold
            else FontWeight.Normal
        )
    }
}

// DINH DANG TIEN VIET NAM

private fun formatOrderMoney(value: Long): String {

    return NumberFormat.getIntegerInstance(
        Locale("vi", "VN")
    ).format(value) + " đ"
}
