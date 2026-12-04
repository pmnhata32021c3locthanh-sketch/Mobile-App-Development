
package com.example.cashgo1.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

private val DetailBlue = Color(0xFF0879F9)
private val DetailGreen = Color(0xFF16A05D)
private val DetailOrange = Color(0xFFE69500)
private val DetailBackground = Color(0xFFF7F9FC)

@Composable
fun OrderDetailScreen(
    onBackClick: () -> Unit = {},
    onSupportClick: () -> Unit = {},
    orderId: String = ""
) {

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    val db = remember {
        FirebaseFirestore.getInstance()
    }

    var currentUid by remember {
        mutableStateOf(auth.currentUser?.uid)
    }

    var order by remember {
        mutableStateOf<DocumentSnapshot?>(null)
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    // THEO DOI DANG NHAP

    DisposableEffect(auth) {

        val listener =
            FirebaseAuth.AuthStateListener {

                currentUid = it.currentUser?.uid
            }

        auth.addAuthStateListener(listener)

        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    // LAY CHI TIET DON HANG TU FIREBASE

    DisposableEffect(orderId, currentUid) {

        order = null
        isLoading = true
        errorMessage = ""

        val uid = currentUid

        val listener = when {

            uid == null -> {

                errorMessage =
                    "Bạn chưa đăng nhập"

                isLoading = false

                null
            }

            orderId.isBlank() ||
                    orderId.contains("/") -> {

                errorMessage =
                    "Không tìm thấy mã đơn hàng"

                isLoading = false

                null
            }

            else -> {

                db.collection("demoOrders")
                    .document(orderId)
                    .addSnapshotListener { snapshot, error ->

                        isLoading = false

                        if (error != null) {

                            order = null

                            errorMessage =
                                "Không thể tải đơn hàng: " +
                                        "${error.message}"

                        } else if (
                            snapshot == null ||
                            !snapshot.exists()
                        ) {

                            order = null

                            errorMessage =
                                "Đơn hàng không tồn tại"

                        } else if (
                            snapshot.getString("userId")
                            != uid
                        ) {

                            order = null

                            errorMessage =
                                "Bạn không có quyền xem đơn hàng này"

                        } else if (
                            snapshot.getBoolean("isDemo")
                            != true
                        ) {

                            order = null

                            errorMessage =
                                "Đây không phải đơn hàng mô phỏng"

                        } else {

                            errorMessage = ""

                            order = snapshot
                        }
                    }
            }
        }

        onDispose {
            listener?.remove()
        }
    }

    // GIAO DIEN CHINH

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        // HEADER

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(
                    horizontal = 20.dp,
                    vertical = 18.dp
                ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        Color(0xFFF1F5FA),
                        CircleShape
                    )
                    .clickable {
                        onBackClick()
                    },

                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text = "‹",
                    fontSize = 30.sp,
                    color = Color(0xFF222222)
                )
            }

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Text(
                text = "Chi tiết đơn hàng",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF222222)
            )
        }

        // TRANG THAI DANG TAI

        if (isLoading) {

            Box(
                modifier = Modifier.fillMaxSize(),

                contentAlignment =
                    Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    CircularProgressIndicator(
                        color = DetailBlue
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "Đang tải đơn hàng...",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

        } else if (errorMessage.isNotEmpty()) {

            // TRANG THAI LOI

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),

                contentAlignment =
                    Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Không thể hiển thị đơn hàng",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = errorMessage,
                        fontSize = 14.sp,
                        color = Color.Red,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    Button(
                        onClick = onBackClick,

                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = DetailBlue
                            )
                    ) {

                        Text("Quay lại")
                    }
                }
            }

        } else {

            val currentOrder = order

            if (currentOrder != null) {

                // DU LIEU DON HANG

                val productName =
                    currentOrder.getString("productName")
                        ?: "Sản phẩm"

                val platform =
                    currentOrder.getString("platform")
                        ?: "Không xác định"

                val productLink =
                    currentOrder.getString("productLink")
                        ?: ""

                val price =
                    currentOrder.getLong("price")
                        ?: 0L

                val cashbackRate =
                    currentOrder.getLong("cashbackRate")
                        ?: 0L

                val cashback =
                    currentOrder.getLong("cashback")
                        ?: 0L

                val status =
                    currentOrder.getString("status")
                        ?: ""

                val createdAt =
                    currentOrder.getTimestamp("createdAt")

                val approvedAt =
                    currentOrder.getTimestamp("approvedAt")

                val isApproved =
                    status == "approved"

                val isPending =
                    status == "pending"

                val isCancelled =
                    status == "cancelled" ||
                            status == "canceled" ||
                            status == "rejected"

                val statusColor = when {

                    isApproved -> DetailGreen

                    isPending -> DetailOrange

                    isCancelled -> Color.Red

                    else -> Color.Gray
                }

                val statusTitle = when {

                    isApproved ->
                        "Hoàn tiền thành công"

                    isPending ->
                        "Đang chờ xác nhận"

                    isCancelled ->
                        "Đơn hàng đã hủy"

                    else ->
                        "Chưa xác định"
                }

                val statusDescription = when {

                    isApproved ->
                        "Tiền hoàn đã được cộng vào ví mô phỏng"

                    isPending ->
                        "Đơn hàng đang chờ duyệt hoàn tiền"

                    isCancelled ->
                        "Đơn hàng không được hoàn tiền"

                    else ->
                        "Chưa có thông tin xử lý"
                }

                val platformDisplay =
                    if (platform == "TikTok") {
                        "TikTok Shop"
                    } else {
                        platform
                    }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(
                            rememberScrollState()
                        )
                        .padding(16.dp)
                ) {

                    // THONG BAO DEMO

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color(0xFFEAF3FF),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(12.dp)
                    ) {

                        Text(
                            text = "Đơn hàng mô phỏng - " +
                                    "Không phát sinh tiền thật",

                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = DetailBlue
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    // TRANG THAI DON HANG

                    DetailCard {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        statusColor.copy(
                                            alpha = 0.12f
                                        ),
                                        CircleShape
                                    ),

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Text(
                                    text = when {

                                        isApproved -> "✓"

                                        isPending -> "⌛"

                                        isCancelled -> "×"

                                        else -> "?"
                                    },

                                    fontSize = 25.sp,
                                    color = statusColor
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.width(12.dp)
                            )

                            Column(
                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Text(
                                    text = statusTitle,
                                    fontSize = 16.sp,
                                    fontWeight =
                                        FontWeight.Bold,
                                    color = statusColor
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(
                                    text = statusDescription,
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(
                            modifier = Modifier.height(18.dp)
                        )

                        Text(
                            text = formatDetailMoney(
                                if (isCancelled) {
                                    0L
                                } else {
                                    cashback
                                }
                            ),

                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )

                        Text(
                            text = when {

                                isApproved ->
                                    "Số tiền đã hoàn (Demo)"

                                isPending ->
                                    "Số tiền hoàn dự kiến"

                                isCancelled ->
                                    "Số tiền được hoàn"

                                else ->
                                    "Tiền hoàn mô phỏng"
                            },

                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    // TIEN TRINH HOAN TIEN

                    DetailCard {

                        DetailTitle(
                            "Tiến trình hoàn tiền"
                        )

                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )

                        TimelineItem(

                            title =
                                "Đã tạo đơn hàng",

                            date =
                                formatDetailDate(createdAt),

                            completed = true,

                            showLine = true
                        )

                        TimelineItem(

                            title =
                                "Đã ghi nhận đơn hàng",

                            date =
                                "Đã lưu vào hệ thống CashGo",

                            completed = true,

                            showLine = true
                        )

                        TimelineItem(

                            title =
                                "Xác nhận đơn hàng",

                            date = when {

                                isApproved ->
                                    formatDetailDate(
                                        approvedAt
                                    )

                                isCancelled ->
                                    "Đơn hàng đã hủy"

                                isPending ->
                                    "Đang chờ xác nhận"

                                else ->
                                    "Chưa xác định"
                            },

                            completed = isApproved,

                            showLine = true
                        )

                        TimelineItem(

                            title =
                                "Hoàn tiền thành công",

                            date = when {

                                isApproved ->
                                    formatDetailDate(
                                        approvedAt
                                    )

                                isCancelled ->
                                    "Không được hoàn tiền"

                                else ->
                                    "Chưa hoàn tiền"
                            },

                            completed = isApproved,

                            showLine = false
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    // THONG TIN SAN PHAM

                    DetailCard {

                        DetailTitle(
                            "Thông tin sản phẩm"
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(
                                        if (
                                            platform == "TikTok"
                                        ) {
                                            Color(0xFFF1F1F1)
                                        } else {
                                            Color(0xFFFFF1E8)
                                        },

                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    ),

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Text(
                                    text = if (
                                        platform == "TikTok"
                                    ) {
                                        "🎵"
                                    } else {
                                        "🛍️"
                                    },

                                    fontSize = 30.sp
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.width(12.dp)
                            )

                            Column(
                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Text(
                                    text = productName,
                                    fontSize = 15.sp,
                                    fontWeight =
                                        FontWeight.Bold
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(5.dp)
                                )

                                Text(
                                    text = platformDisplay,
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(
                                    text =
                                        formatDetailMoney(price),

                                    fontSize = 14.sp,
                                    fontWeight =
                                        FontWeight.Bold,
                                    color = DetailBlue
                                )
                            }
                        }

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        MoneyRow(
                            label = "Nền tảng",
                            value = platformDisplay
                        )

                        if (productLink.isNotBlank()) {

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            Text(
                                text = "Link sản phẩm",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Text(
                                text = productLink,
                                fontSize = 12.sp,
                                color = DetailBlue
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    // CHI TIET HOAN TIEN

                    DetailCard {

                        DetailTitle(
                            "Chi tiết hoàn tiền"
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        MoneyRow(
                            label = "Giá trị đơn hàng",
                            value = formatDetailMoney(price)
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        MoneyRow(
                            label = "Tỷ lệ hoàn tiền",
                            value = "$cashbackRate%"
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        HorizontalDivider(
                            color = Color(0xFFEEEEEE)
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        MoneyRow(
                            label = "Tiền hoàn dự kiến",
                            value = formatDetailMoney(
                                cashback
                            ),
                            highlight = true
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        MoneyRow(
                            label = "Tiền đã hoàn",

                            value = formatDetailMoney(
                                if (isApproved) {
                                    cashback
                                } else {
                                    0L
                                }
                            ),

                            highlight = true
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        MoneyRow(
                            label = "Tiền đang chờ",

                            value = formatDetailMoney(
                                if (isPending) {
                                    cashback
                                } else {
                                    0L
                                }
                            )
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    // THONG TIN DON HANG

                    DetailCard {

                        DetailTitle(
                            "Thông tin đơn hàng"
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Text(
                            text = "Mã đơn hàng",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = currentOrder.id,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DetailBlue
                        )

                        Spacer(
                            modifier = Modifier.height(14.dp)
                        )

                        MoneyRow(
                            label = "Ngày tạo đơn",

                            value =
                                formatDetailDate(createdAt)
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        MoneyRow(
                            label = "Ngày xác nhận",

                            value = if (isApproved) {

                                formatDetailDate(approvedAt)

                            } else {

                                "Chưa xác nhận"
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        MoneyRow(
                            label = "Loại đơn hàng",
                            value = "Mô phỏng"
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        MoneyRow(
                            label = "Trạng thái",
                            value = statusTitle
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    // NUT HO TRO

                    Button(
                        onClick = onSupportClick,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),

                        shape =
                            RoundedCornerShape(12.dp),

                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = DetailBlue
                            )
                    ) {

                        Text(
                            text = "Liên hệ hỗ trợ",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    // NUT QUAY LAI

                    OutlinedButton(
                        onClick = onBackClick,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),

                        shape =
                            RoundedCornerShape(12.dp)
                    ) {

                        Text(
                            text = "Quay lại danh sách đơn hàng",
                            color = DetailBlue,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )
                }
            }
        }
    }
}

// CARD CHI TIET

@Composable
private fun DetailCard(
    content: @Composable ColumnScope.() -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(16.dp)
            )
            .padding(18.dp),

        content = content
    )
}

// TIEU DE CARD

@Composable
private fun DetailTitle(
    title: String
) {

    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF222222)
    )
}

// TIEN TRINH DON HANG

@Composable
private fun TimelineItem(
    title: String,
    date: String,
    completed: Boolean,
    showLine: Boolean
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.Top
    ) {

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(
                        if (completed) {
                            DetailGreen
                        } else {
                            Color.LightGray
                        },

                        CircleShape
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text = if (completed) {
                        "✓"
                    } else {
                        ""
                    },

                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (showLine) {

                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(48.dp)
                        .background(
                            if (completed) {

                                DetailGreen.copy(
                                    alpha = 0.3f
                                )

                            } else {

                                Color(0xFFDDE6F0)
                            }
                        )
                )
            }
        }

        Spacer(
            modifier = Modifier.width(12.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 2.dp)
        ) {

            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,

                color = if (completed) {
                    Color(0xFF333333)
                } else {
                    Color.Gray
                }
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = date,
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

// DONG THONG TIN

@Composable
private fun MoneyRow(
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

            modifier = Modifier.weight(1f),

            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(
            modifier = Modifier.width(12.dp)
        )

        Text(
            text = value,

            modifier = Modifier.weight(1f),

            fontSize = 13.sp,

            fontWeight = FontWeight.Bold,

            textAlign = TextAlign.End,

            color = if (highlight) {
                DetailBlue
            } else {
                Color(0xFF333333)
            }
        )
    }
}

// DINH DANG TIEN

private fun formatDetailMoney(
    amount: Long
): String {

    return NumberFormat
        .getIntegerInstance(
            Locale("vi", "VN")
        )
        .format(amount) + " đ"
}

// DINH DANG NGAY GIO

private fun formatDetailDate(
    timestamp: Timestamp?
): String {

    if (timestamp == null) {
        return "Chưa có thông tin"
    }

    val formatter = SimpleDateFormat(
        "dd/MM/yyyy - HH:mm",
        Locale("vi", "VN")
    )

    return formatter.format(
        timestamp.toDate()
    )
}
