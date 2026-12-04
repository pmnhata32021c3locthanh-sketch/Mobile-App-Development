
package com.example.cashgo1.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashgo1.data.FirebaseRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

private val WalletBlue = Color(0xFF0879F9)
private val WalletGreen = Color(0xFF16A05D)

private fun formatWalletMoney(amount: Long): String {
    return NumberFormat
        .getNumberInstance(Locale("vi", "VN"))
        .format(amount) + " đ"
}

private data class WalletTransaction(
    val id: String,
    val title: String,
    val amount: Long,
    val date: Long,
    val isWithdrawal: Boolean
)

@Composable
fun WalletScreen(
    onHomeClick: () -> Unit = {},
    onOrdersClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onWithdrawClick: () -> Unit = {}
) {

    var balance by remember { mutableStateOf(0L) }
    var pendingCashback by remember { mutableStateOf(0L) }
    var totalCashback by remember { mutableStateOf(0L) }
    var totalWithdrawn by remember { mutableStateOf(0L) }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    var showWithdrawDialog by remember {
        mutableStateOf(false)
    }

    var withdrawAmount by remember {
        mutableStateOf("")
    }

    var withdrawError by remember {
        mutableStateOf("")
    }

    var successMessage by remember {
        mutableStateOf("")
    }

    var isWithdrawing by remember {
        mutableStateOf(false)
    }

    var cashbackTransactions by remember {
        mutableStateOf<List<WalletTransaction>>(emptyList())
    }

    var withdrawalTransactions by remember {
        mutableStateOf<List<WalletTransaction>>(emptyList())
    }

    var ordersError by remember {
        mutableStateOf("")
    }

    var withdrawalsError by remember {
        mutableStateOf("")
    }

    var ordersLoading by remember {
        mutableStateOf(true)
    }

    var withdrawalsLoading by remember {
        mutableStateOf(true)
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

    // KET NOI FIREBASE REALTIME

    DisposableEffect(currentUid) {

        balance = 0L
        pendingCashback = 0L
        totalCashback = 0L
        totalWithdrawn = 0L

        cashbackTransactions = emptyList()
        withdrawalTransactions = emptyList()

        errorMessage = ""
        ordersError = ""
        withdrawalsError = ""
        successMessage = ""
        withdrawError = ""
        withdrawAmount = ""
        showWithdrawDialog = false

        isLoading = true
        ordersLoading = true
        withdrawalsLoading = true

        var walletListener: ListenerRegistration? = null
        var ordersListener: ListenerRegistration? = null
        var withdrawalsListener: ListenerRegistration? = null

        val uid = currentUid

        if (uid == null) {

            errorMessage = "Bạn chưa đăng nhập"

            isLoading = false
            ordersLoading = false
            withdrawalsLoading = false

        } else {

            // LAY SO DU VI MO PHONG

            try {

                walletListener =
                    FirebaseRepository.observeDemoWallet(

                        onResult = { document ->

                            balance =
                                document?.getLong("balance") ?: 0L

                            pendingCashback =
                                document?.getLong("pendingCashback") ?: 0L

                            totalCashback =
                                document?.getLong("totalCashback") ?: 0L

                            totalWithdrawn =
                                document?.getLong("totalWithdrawn") ?: 0L

                            errorMessage = ""
                            isLoading = false
                        },

                        onError = { error ->

                            errorMessage =
                                error.message ?: "Không thể tải ví demo"

                            isLoading = false
                        }
                    )

            } catch (e: Exception) {

                errorMessage =
                    e.message ?: "Không thể kết nối Firebase"

                isLoading = false
            }

            // LAY LICH SU HOAN TIEN

            try {

                ordersListener =
                    FirebaseRepository.observeDemoOrders(

                        onResult = { documents ->

                            cashbackTransactions = documents
                                .filter {
                                    it.getString("status") == "approved"
                                }
                                .map { doc ->

                                    WalletTransaction(

                                        id = "cashback_${doc.id}",

                                        title = "Hoàn tiền ${
                                            doc.getString("platform")
                                                ?: ""
                                        } - ${
                                            doc.getString("productName")
                                                ?: "Đơn hàng"
                                        }",

                                        amount =
                                            doc.getLong("cashback") ?: 0L,

                                        date =
                                            doc.getTimestamp("approvedAt")
                                                ?.toDate()?.time
                                                ?: doc.getTimestamp("createdAt")
                                                    ?.toDate()?.time
                                                ?: 0L,

                                        isWithdrawal = false
                                    )
                                }

                            ordersError = ""
                            ordersLoading = false
                        },

                        onError = { error ->

                            cashbackTransactions = emptyList()

                            ordersError =
                                error.message
                                    ?: "Không thể tải lịch sử hoàn tiền"

                            ordersLoading = false
                        }
                    )

            } catch (e: Exception) {

                ordersError =
                    e.message ?: "Lỗi tải lịch sử hoàn tiền"

                ordersLoading = false
            }

            // LAY LICH SU RUT TIEN

            try {

                withdrawalsListener =
                    FirebaseFirestore.getInstance()
                        .collection("demoWithdrawals")
                        .whereEqualTo("userId", uid)
                        .addSnapshotListener { snapshot, error ->

                            if (error != null) {

                                withdrawalTransactions = emptyList()

                                withdrawalsError =
                                    error.message
                                        ?: "Không thể tải lịch sử rút tiền"

                            } else {

                                withdrawalTransactions =
                                    snapshot?.documents
                                        .orEmpty()
                                        .map { doc ->

                                            WalletTransaction(

                                                id = "withdraw_${doc.id}",

                                                title = "Rút tiền mô phỏng",

                                                amount =
                                                    doc.getLong("amount")
                                                        ?: 0L,

                                                date =
                                                    doc.getTimestamp("createdAt")
                                                        ?.toDate()?.time
                                                        ?: 0L,

                                                isWithdrawal = true
                                            )
                                        }

                                withdrawalsError = ""
                            }

                            withdrawalsLoading = false
                        }

            } catch (e: Exception) {

                withdrawalsError =
                    e.message ?: "Lỗi tải lịch sử rút tiền"

                withdrawalsLoading = false
            }
        }

        onDispose {

            walletListener?.remove()
            ordersListener?.remove()
            withdrawalsListener?.remove()
        }
    }

    val transactions = (
            cashbackTransactions + withdrawalTransactions
            ).sortedByDescending { it.date }

    // GIAO DIEN VI TIEN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        // HEADER

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(
                    horizontal = 20.dp,
                    vertical = 20.dp
                )
        ) {

            Text(
                text = "Ví tiền của tôi",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF222222)
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Quản lý số dư và lịch sử hoàn tiền",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Chế độ mô phỏng - Không có tiền thật",
                fontSize = 12.sp,
                color = WalletBlue,
                fontWeight = FontWeight.Medium
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),

            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 16.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            // TRANG THAI TAI DU LIEU

            if (isLoading) {

                item {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),

                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = WalletBlue
                        )
                    }
                }
            }

            // THONG BAO LOI

            if (errorMessage.isNotEmpty()) {

                item {

                    Text(
                        text = errorMessage,
                        color = Color.Red,
                        fontSize = 13.sp
                    )
                }
            }

            // THONG BAO RUT TIEN THANH CONG

            if (successMessage.isNotEmpty()) {

                item {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color(0xFFE8F8EF),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(14.dp)
                    ) {

                        Text(
                            text = successMessage,
                            color = WalletGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // THE SO DU VI

            item {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            WalletBlue,
                            RoundedCornerShape(18.dp)
                        )
                        .padding(20.dp)
                ) {

                    Text(
                        text = "Tổng số dư ví mô phỏng",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (
                            isLoading ||
                            errorMessage.isNotEmpty()
                        ) {
                            "—"
                        } else {
                            formatWalletMoney(
                                balance + pendingCashback
                            )
                        },

                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        Column {

                            Text(
                                text = "Có thể rút demo",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )

                            Spacer(
                                modifier = Modifier.height(5.dp)
                            )

                            Text(
                                text = if (
                                    isLoading ||
                                    errorMessage.isNotEmpty()
                                ) {
                                    "—"
                                } else {
                                    formatWalletMoney(balance)
                                },

                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Column {

                            Text(
                                text = "Đang chờ hoàn",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )

                            Spacer(
                                modifier = Modifier.height(5.dp)
                            )

                            Text(
                                text = if (
                                    isLoading ||
                                    errorMessage.isNotEmpty()
                                ) {
                                    "—"
                                } else {
                                    formatWalletMoney(pendingCashback)
                                },

                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // THONG KE HOAN TIEN

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    WalletStatCard(
                        modifier = Modifier.weight(1f),

                        title = "Tổng tiền đã hoàn",

                        amount = if (
                            isLoading ||
                            errorMessage.isNotEmpty()
                        ) {
                            "—"
                        } else {
                            formatWalletMoney(totalCashback)
                        },

                        color = WalletGreen
                    )

                    WalletStatCard(
                        modifier = Modifier.weight(1f),

                        title = "Tổng tiền đã rút",

                        amount = if (
                            isLoading ||
                            errorMessage.isNotEmpty()
                        ) {
                            "—"
                        } else {
                            formatWalletMoney(totalWithdrawn)
                        },

                        color = WalletBlue
                    )
                }
            }

            // NUT RUT TIEN MO PHONG

            item {

                Button(

                    onClick = {

                        withdrawAmount = ""
                        withdrawError = ""
                        successMessage = ""
                        showWithdrawDialog = true
                    },

                    enabled = !isLoading &&
                            errorMessage.isEmpty() &&
                            balance >= 1000L &&
                            !isWithdrawing,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),

                    shape = RoundedCornerShape(12.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = WalletBlue
                    )
                ) {

                    Text(
                        text = "💸 Rút tiền mô phỏng",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {

                Text(
                    text = "Số tiền rút demo tối thiểu: 1.000 đ. " +
                            "Không chuyển tiền về ngân hàng thật.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            // LICH SU GIAO DICH

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "Lịch sử giao dịch",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222)
                    )

                    Text(
                        text = "${transactions.size} giao dịch",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            if (ordersError.isNotEmpty()) {

                item {

                    Text(
                        text = ordersError,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }
            }

            if (withdrawalsError.isNotEmpty()) {

                item {

                    Text(
                        text = withdrawalsError,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }
            }

            if (ordersLoading || withdrawalsLoading) {

                item {

                    Text(
                        text = "Đang tải lịch sử giao dịch...",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }

            if (
                transactions.isEmpty() &&
                !ordersLoading &&
                !withdrawalsLoading &&
                ordersError.isEmpty() &&
                withdrawalsError.isEmpty() &&
                currentUid != null
            ) {

                item {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White,
                                RoundedCornerShape(14.dp)
                            )
                            .padding(30.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "📋",
                            fontSize = 40.sp
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(
                            text = "Chưa có giao dịch mô phỏng",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            items(
                items = transactions,
                key = { it.id }
            ) { transaction ->

                WalletTransactionCard(transaction)
            }
        }

        // THANH DIEU HUONG

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(1.dp, Color(0xFFF0F0F0))
                .padding(vertical = 11.dp),

            horizontalArrangement =
                Arrangement.SpaceAround,

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            WalletBottomItem(
                icon = "🏠",
                label = "Trang chủ",
                onClick = onHomeClick
            )

            WalletBottomItem(
                icon = "📦",
                label = "Đơn hàng",
                onClick = onOrdersClick
            )

            WalletBottomItem(
                icon = "💰",
                label = "Ví tiền",
                selected = true,
                onClick = {}
            )

            WalletBottomItem(
                icon = "👤",
                label = "Tài khoản",
                onClick = onProfileClick
            )
        }
    }

    // HOP THOAI RUT TIEN MO PHONG

    if (showWithdrawDialog) {

        AlertDialog(

            onDismissRequest = {

                if (!isWithdrawing) {
                    showWithdrawDialog = false
                }
            },

            title = {

                Text(
                    text = "Rút tiền mô phỏng",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(
                        text = "Số dư khả dụng",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = formatWalletMoney(balance),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = WalletBlue
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    OutlinedTextField(

                        value = withdrawAmount,

                        onValueChange = {

                            withdrawAmount = it
                                .filter { char ->
                                    char in '0'..'9'
                                }
                                .take(15)

                            withdrawError = ""
                        },

                        label = {
                            Text("Số tiền muốn rút")
                        },

                        placeholder = {
                            Text("Ví dụ: 10000")
                        },

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),

                        enabled = !isWithdrawing,

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "Rút tối thiểu 1.000 đ",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    if (withdrawError.isNotEmpty()) {

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(
                            text = withdrawError,
                            fontSize = 12.sp,
                            color = Color.Red
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "Đây là giao dịch giả lập. " +
                                "Không yêu cầu thông tin ngân hàng " +
                                "và không phát sinh tiền thật.",

                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            },

            confirmButton = {

                Button(

                    onClick = {

                        val amount =
                            withdrawAmount.toLongOrNull()

                        withdrawError = ""

                        when {

                            currentUid == null -> {

                                withdrawError =
                                    "Bạn chưa đăng nhập"
                            }

                            isLoading ||
                                    errorMessage.isNotEmpty() -> {

                                withdrawError =
                                    "Chưa thể xác nhận số dư ví"
                            }

                            amount == null -> {

                                withdrawError =
                                    "Vui lòng nhập số tiền hợp lệ"
                            }

                            amount < 1000L -> {

                                withdrawError =
                                    "Số tiền tối thiểu là 1.000 đ"
                            }

                            amount > balance -> {

                                withdrawError =
                                    "Số dư không đủ"
                            }

                            else -> {

                                isWithdrawing = true

                                scope.launch {

                                    try {

                                        FirebaseRepository
                                            .withdrawDemoMoney(amount)

                                        successMessage =
                                            "✓ Rút ${
                                                formatWalletMoney(amount)
                                            } mô phỏng thành công"

                                        showWithdrawDialog = false
                                        withdrawAmount = ""

                                    } catch (e: CancellationException) {

                                        throw e

                                    } catch (e: Exception) {

                                        withdrawError =
                                            "Rút tiền thất bại: ${e.message}"

                                    } finally {

                                        isWithdrawing = false
                                    }
                                }
                            }
                        }
                    },

                    enabled = !isWithdrawing,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = WalletBlue
                    )
                ) {

                    Text(
                        text = if (isWithdrawing) {
                            "Đang xử lý..."
                        } else {
                            "Xác nhận"
                        }
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        showWithdrawDialog = false
                    },

                    enabled = !isWithdrawing
                ) {

                    Text("Hủy")
                }
            }
        )
    }
}

// GIAO DIEN LICH SU GIAO DICH

@Composable
private fun WalletTransactionCard(
    transaction: WalletTransaction
) {

    val transactionColor =
        if (transaction.isWithdrawal) {
            Color(0xFFE05252)
        } else {
            WalletGreen
        }

    val dateText =
        if (transaction.date > 0L) {

            SimpleDateFormat(
                "dd/MM/yyyy - HH:mm",
                Locale.getDefault()
            ).format(java.util.Date(transaction.date))

        } else {

            "Đang cập nhật thời gian"
        }

    Row(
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
            .padding(14.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    transactionColor.copy(alpha = 0.12f),
                    RoundedCornerShape(12.dp)
                ),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = if (transaction.isWithdrawal) {
                    "↑"
                } else {
                    "↓"
                },

                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = transactionColor
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = transaction.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF222222)
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = dateText,
                fontSize = 11.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Thành công (Demo)",
                fontSize = 11.sp,
                color = WalletGreen
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = (
                    if (transaction.isWithdrawal) "-" else "+"
                    ) + formatWalletMoney(transaction.amount),

            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = transactionColor
        )
    }
}

// THE THONG KE VI

@Composable
private fun WalletStatCard(
    modifier: Modifier = Modifier,
    title: String,
    amount: String,
    color: Color
) {

    Column(
        modifier = modifier
            .background(
                Color.White,
                RoundedCornerShape(14.dp)
            )
            .border(
                1.dp,
                Color(0xFFEDF0F4),
                RoundedCornerShape(14.dp)
            )
            .padding(14.dp)
    ) {

        Text(
            text = title,
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = amount,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

// THANH DIEU HUONG

@Composable
private fun WalletBottomItem(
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

            color = if (selected) {
                WalletBlue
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
