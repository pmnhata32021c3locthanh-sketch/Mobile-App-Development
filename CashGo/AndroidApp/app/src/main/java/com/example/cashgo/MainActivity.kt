package com.example.cashgo

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

// ================================
// 1. MÀU SẮC VÀ DỮ LIỆU
// ================================

private val Blue = Color(0xFF087CF0)
private val Green = Color(0xFF159B65)
private val LightBlue = Color(0xFFF2F7FE)

private fun money(n: Long): String {
    return NumberFormat
        .getIntegerInstance(Locale("vi", "VN"))
        .format(n) + "đ"
}

data class Product(
    val name: String,
    val price: Long,
    val rate: Int,
    val icon: String,
    val shop: String = "Shopee"
) {
    val reward: Long
        get() = price * rate / 100
}

data class Order(
    val product: Product,
    val status: String,
    val id: String
)

// ================================
// 2. MAIN ACTIVITY
// ================================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Blue,
                    background = Color.White,
                    surface = Color.White
                )
            ) {
                CashGo()
            }
        }
    }
}

// ================================
// 3. COMPONENT DÙNG CHUNG
// ================================

@Composable
private fun Action(
    label: String,
    click: () -> Unit
) {
    Button(
        onClick = click,
        modifier = Modifier
            .fillMaxWidth()
            .height(49.dp),
        shape = RoundedCornerShape(9.dp)
    ) {
        Text(label)
    }
}

@Composable
private fun Field(
    value: String,
    change: (String) -> Unit,
    label: String,
    password: Boolean = false,
    number: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = change,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        visualTransformation =
            if (password)
                PasswordVisualTransformation()
            else
                VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = when {
                number -> KeyboardType.Number
                password -> KeyboardType.Password
                else -> KeyboardType.Text
            }
        )
    )
}

@Composable
private fun Heading(s: String) {
    Text(
        text = s,
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun Panel(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = LightBlue
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun Line(a: String, b: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = a,
            modifier = Modifier.weight(1f),
            color = Color.DarkGray
        )

        Text(
            text = b,
            fontWeight = FontWeight.Medium
        )
    }
}

// ================================
// 4. ỨNG DỤNG CASHGO
// ================================

@Composable
private fun CashGo() {

    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current

    // Danh sách sản phẩm mẫu

    val products = remember {
        listOf(
            Product(
                "Tai nghe Bluetooth Sony WH-CH520",
                1290000,
                3,
                "🎧"
            ),
            Product(
                "Áo thun form rộng",
                199000,
                5,
                "👕"
            ),
            Product(
                "Son môi lì",
                250000,
                5,
                "💄"
            ),
            Product(
                "Giày thể thao",
                680000,
                4,
                "👟"
            )
        )
    }

    // Quản lý trạng thái ứng dụng

    var page by remember { mutableStateOf(0) }

    var name by remember {
        mutableStateOf("Nguyễn Văn A")
    }

    var email by remember { mutableStateOf("") }

    var password by remember { mutableStateOf("") }

    var phone by remember { mutableStateOf("") }

    var agreed by remember { mutableStateOf(false) }

    var error by remember { mutableStateOf("") }

    var link by remember { mutableStateOf("") }

    var selected by remember {
        mutableStateOf(products[0])
    }

    var balance by remember {
        mutableStateOf(125400L)
    }

    var amount by remember {
        mutableStateOf("100000")
    }

    var lastAmount by remember {
        mutableStateOf(0L)
    }

    var method by remember {
        mutableStateOf("Ngân hàng")
    }

    var bank by remember {
        mutableStateOf("Vietcombank")
    }

    var account by remember {
        mutableStateOf("1234567890")
    }

    var filter by remember {
        mutableStateOf("Tất cả")
    }

    var detail by remember {
        mutableStateOf(
            Order(
                products[0],
                "Đang chờ",
                "SHP123456789"
            )
        )
    }

    var dialog by remember {
        mutableStateOf("")
    }

    // Danh sách đơn hàng

    val orders = remember {
        mutableStateListOf(
            Order(
                products[0],
                "Đang chờ",
                "SHP123456789"
            ),
            Order(
                products[1],
                "Đã ghi nhận",
                "SHP123456790"
            ),
            Order(
                products[2],
                "Hoàn thành",
                "SHP123456791"
            ),
            Order(
                products[3],
                "Đã hủy",
                "SHP123456792"
            )
        )
    }

    // Lịch sử giao dịch

    val history = remember {
        mutableStateListOf(
            "+12.500đ • Hoàn tiền đơn hàng",
            "-100.000đ • Rút tiền về ngân hàng",
            "+38.700đ • Hoàn tiền đơn hàng"
        )
    }

    // Hàm chuyển màn hình

    fun go(p: Int) {
        error = ""
        page = p
    }

    // Kiểm tra link Shopee và TikTok

    fun validLink(): Boolean {

        val uri = Uri.parse(link.trim())
        val host = uri.host?.lowercase() ?: ""

        return uri.scheme == "https" &&
                (
                        host == "shopee.vn" ||
                                host.endsWith(".shopee.vn") ||
                                host == "tiktok.com" ||
                                host.endsWith(".tiktok.com")
                        )
    }

    // Tự động chuyển Splash Screen

    LaunchedEffect(page) {
        if (page == 0) {
            delay(1500)
            go(1)
        }
    }

    // Xử lý nút quay lại

    BackHandler(enabled = page > 0) {
        go(
            when (page) {
                1 -> 0
                2, 3 -> page - 1
                4 -> 3
                5 -> 4
                7, 9, 11, 14 -> 6
                8 -> 7
                10 -> 9
                12 -> 11
                13 -> 11
                else -> 6
            }
        )
    }

    // Hộp thoại thông báo

    if (dialog.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { dialog = "" },
            title = { Text("CashGo") },
            text = { Text(dialog) },
            confirmButton = {
                TextButton(
                    onClick = { dialog = "" }
                ) {
                    Text("Đóng")
                }
            }
        )
    }

    // ================================
    // 5. THANH ĐIỀU HƯỚNG
    // ================================

    Scaffold(
        containerColor =
            if (page == 0) Blue else Color.White,

        bottomBar = {

            if (page in listOf(6, 9, 11, 14)) {

                NavigationBar(
                    containerColor = Color.White
                ) {

                    val items = listOf(
                        Triple(6, "⌂", "Trang chủ"),
                        Triple(9, "▤", "Đơn hàng"),
                        Triple(7, "↗", "Tạo link"),
                        Triple(11, "▣", "Ví"),
                        Triple(14, "♙", "Tài khoản")
                    )

                    items.forEach { (p, icon, title) ->

                        NavigationBarItem(
                            selected = page == p,
                            onClick = {
                                if (p == 7)
                                    go(6)
                                else
                                    go(p)
                            },
                            icon = {
                                Text(icon, fontSize = 23.sp)
                            },
                            label = {
                                Text(title, fontSize = 10.sp)
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),

            verticalArrangement =
                Arrangement.spacedBy(15.dp)
        ) {

            // Nút quay lại

            if (page in listOf(5, 7, 8, 10, 12, 13)) {

                TextButton(
                    onClick = {
                        go(
                            when (page) {
                                5 -> 4
                                8 -> 7
                                10 -> 9
                                13 -> 11
                                12 -> 11
                                else -> 6
                            }
                        )
                    }
                ) {
                    Text("‹ Quay lại")
                }
            }

            when (page) {

                // ============================
                // MÀN HÌNH 1: SPLASH SCREEN
                // ============================

                0 -> {

                    Spacer(Modifier.height(170.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            "🛍️",
                            fontSize = 90.sp
                        )

                        Text(
                            "CashGo",
                            fontSize = 42.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Mua sắm thông minh\n" +
                                    "Hoàn tiền dễ dàng",
                            color = Color.White
                        )
                    }
                }

                // ============================
                // MÀN HÌNH 2, 3, 4: ONBOARDING
                // ============================

                1, 2, 3 -> {

                    val titles = listOf(
                        "Mua sắm qua CashGo",
                        "Theo dõi và nhận tiền hoàn",
                        "Mua sắm thông minh hơn"
                    )

                    val descriptions = listOf(
                        "Dán link sản phẩm Shopee hoặc " +
                                "TikTok Shop để nhận hoàn tiền.",

                        "Đơn hàng được ghi nhận, tiền hoàn " +
                                "sẽ được cộng vào ví của bạn.",

                        "So sánh giá sau hoàn tiền và " +
                                "săn ưu đãi tốt nhất."
                    )

                    Spacer(Modifier.height(75.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(24.dp)
                    ) {

                        Text(
                            listOf("🛍️", "💰", "🎁")[page - 1],
                            fontSize = 115.sp
                        )

                        Heading(titles[page - 1])

                        Text(descriptions[page - 1])

                        Text(
                            (1..3).joinToString("  ") {
                                if (it == page) "●" else "○"
                            },
                            color = Blue
                        )
                    }

                    Spacer(Modifier.height(45.dp))

                    Action(
                        if (page == 3)
                            "Bắt đầu"
                        else
                            "Tiếp tục"
                    ) {
                        go(page + 1)
                    }
                }

                // ============================
                // MÀN HÌNH 5, 6: ĐĂNG NHẬP
                // VÀ ĐĂNG KÝ
                // ============================

                4, 5 -> {

                    Heading(
                        if (page == 4)
                            "🛍️ CashGo"
                        else
                            "Tạo tài khoản"
                    )

                    Text(
                        if (page == 4)
                            "Chào mừng bạn trở lại"
                        else
                            "Bắt đầu mua sắm và nhận hoàn tiền"
                    )

                    if (page == 5) {

                        Field(
                            name,
                            { name = it },
                            "Họ và tên"
                        )
                    }

                    Field(
                        email,
                        { email = it },
                        "Email"
                    )

                    if (page == 5) {

                        Field(
                            phone,
                            { phone = it },
                            "Số điện thoại",
                            number = true
                        )
                    }

                    Field(
                        password,
                        { password = it },
                        "Mật khẩu",
                        password = true
                    )

                    if (page == 5) {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Checkbox(
                                checked = agreed,
                                onCheckedChange = {
                                    agreed = it
                                }
                            )

                            Text(
                                "Tôi đồng ý điều khoản sử dụng " +
                                        "và chính sách bảo mật"
                            )
                        }
                    }

                    if (page == 4) {

                        TextButton(
                            onClick = {
                                dialog =
                                    "Chức năng đặt lại mật khẩu " +
                                            "cần dịch vụ xác thực."
                            }
                        ) {
                            Text("Quên mật khẩu?")
                        }
                    }

                    Action(
                        if (page == 4)
                            "Đăng nhập"
                        else
                            "Đăng ký"
                    ) {

                        if (
                            !email.contains("@") ||
                            password.length < 6 ||
                            (
                                    page == 5 &&
                                            (
                                                    !agreed ||
                                                            name.isBlank() ||
                                                            phone.isBlank()
                                                    )
                                    )
                        ) {

                            error =
                                "Kiểm tra thông tin. " +
                                        "Mật khẩu ít nhất 6 ký tự."

                        } else {

                            go(
                                if (page == 5) 4 else 6
                            )
                        }
                    }

                    if (page == 4) {

                        Text("Hoặc")

                        OutlinedButton(
                            onClick = {
                                dialog =
                                    "Đăng nhập Google cần " +
                                            "cấu hình Firebase Authentication."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Google")
                        }

                        OutlinedButton(
                            onClick = {
                                dialog =
                                    "Đăng nhập Apple cần " +
                                            "cấu hình xác thực."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Apple")
                        }
                    }

                    TextButton(
                        onClick = {
                            go(if (page == 4) 5 else 4)
                        }
                    ) {

                        Text(
                            if (page == 4)
                                "Chưa có tài khoản? Đăng ký"
                            else
                                "Đã có tài khoản? Đăng nhập"
                        )
                    }
                }

                // ============================
                // MÀN HÌNH 7: TRANG CHỦ
                // ============================

                6 -> {

                    Heading("Xin chào, $name")

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Blue
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {

                            Text(
                                "Mua sắm\nNhận hoàn tiền 🛍️",
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        "Dán link sản phẩm Shopee " +
                                "hoặc TikTok Shop"
                    )

                    Field(
                        link,
                        { link = it },
                        "Dán link sản phẩm tại đây"
                    )

                    Action("Lấy link hoàn tiền") {

                        if (validLink()) {

                            selected = products[0].copy(
                                shop =
                                    if (
                                        Uri.parse(link.trim())
                                            .host
                                            ?.contains("tiktok.com")
                                        == true
                                    )
                                        "TikTok Shop"
                                    else
                                        "Shopee"
                            )

                            go(7)

                        } else {

                            error =
                                "Nhập link HTTPS Shopee " +
                                        "hoặc TikTok Shop hợp lệ."
                        }
                    }

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        TextButton(
                            onClick = {
                                dialog =
                                    "Dán link sản phẩm Shopee " +
                                            "vào ô bên trên."
                            }
                        ) {
                            Text("Shopee")
                        }

                        TextButton(
                            onClick = {
                                dialog =
                                    "Dán link sản phẩm TikTok Shop " +
                                            "vào ô bên trên."
                            }
                        ) {
                            Text("TikTok Shop")
                        }

                        TextButton(
                            onClick = {
                                dialog =
                                    "Chọn sản phẩm, tạo link, " +
                                            "mua hàng và theo dõi tiền hoàn."
                            }
                        ) {
                            Text("Hướng dẫn")
                        }
                    }

                    Heading("Sản phẩm hot hôm nay")

                    products.forEach { p ->

                        Panel {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selected = p
                                        link = ""
                                        go(7)
                                    },

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    p.icon,
                                    fontSize = 48.sp
                                )

                                Column(
                                    modifier =
                                        Modifier.padding(10.dp)
                                ) {

                                    Text(
                                        p.name,
                                        fontWeight =
                                            FontWeight.Bold
                                    )

                                    Text(money(p.price))

                                    Text(
                                        "${p.rate}% hoàn tiền",
                                        color = Green
                                    )
                                }
                            }
                        }
                    }
                }

                // ============================
                // MÀN HÌNH 8: CHI TIẾT SẢN PHẨM
                // ============================

                7 -> {

                    Heading("Chi tiết sản phẩm")

                    Text(
                        selected.icon,
                        fontSize = 110.sp,
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )

                    Heading(selected.name)

                    Text(
                        money(selected.price),
                        color = Color.Red,
                        fontSize = 25.sp
                    )

                    Text(selected.shop)

                    Panel {

                        Text(
                            "Hoàn tiền dự kiến",
                            color = Green
                        )

                        Heading(
                            "${selected.rate}% – " +
                                    money(selected.reward)
                        )
                    }

                    Line(
                        "Giá gốc",
                        money(selected.price)
                    )

                    Line(
                        "Tỷ lệ hoàn tiền",
                        "${selected.rate}%"
                    )

                    Line(
                        "Tiền hoàn dự kiến",
                        money(selected.reward)
                    )

                    Line(
                        "Giá sau hoàn",
                        money(
                            selected.price - selected.reward
                        )
                    )

                    Text(
                        "Thông tin sản phẩm là dữ liệu mẫu.",
                        fontSize = 12.sp
                    )

                    Action("Tạo link mua hàng") {
                        go(8)
                    }
                }

                // ============================
                // MÀN HÌNH 9: TẠO LINK THÀNH CÔNG
                // ============================

                8 -> {

                    Text(
                        "✅",
                        fontSize = 80.sp,
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )

                    Heading("Đã tạo link thành công!")

                    Text(
                        "Link demo không có mã " +
                                "tiếp thị liên kết thật."
                    )

                    Panel {

                        Text(
                            selected.icon,
                            fontSize = 48.sp
                        )

                        Text(selected.name)

                        Text(
                            "Hoàn tiền dự kiến: " +
                                    money(selected.reward),
                            color = Green
                        )
                    }

                    Action("Mở link mua hàng") {

                        val url =
                            if (validLink())
                                link.trim()
                            else
                                "https://shopee.vn/"

                        try {

                            ctx.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(url)
                                )
                            )

                        } catch (e: Exception) {

                            dialog =
                                "Không mở được trình duyệt."
                        }
                    }

                    Action("Ghi nhận đơn hàng demo") {

                        orders.add(
                            0,
                            Order(
                                selected,
                                "Đang chờ",
                                "SHP${System.currentTimeMillis()}"
                            )
                        )

                        go(9)
                    }

                    OutlinedButton(
                        onClick = {

                            clipboard.setText(
                                AnnotatedString(
                                    if (validLink())
                                        link.trim()
                                    else
                                        "https://shopee.vn/"
                                )
                            )

                            dialog = "Đã sao chép link."
                        },

                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sao chép link")
                    }

                    TextButton(
                        onClick = {

                            dialog =
                                "Mở link mua hàng. " +
                                        "Đơn hàng thật cần được " +
                                        "đối tác xác nhận."
                        }
                    ) {
                        Text("Xem hướng dẫn")
                    }
                }

                // ============================
                // MÀN HÌNH 10: DANH SÁCH ĐƠN HÀNG
                // ============================

                9 -> {

                    Heading("Đơn hàng của tôi")

                    Row(
                        modifier = Modifier.horizontalScroll(
                            rememberScrollState()
                        ),

                        horizontalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        listOf(
                            "Tất cả",
                            "Đang chờ",
                            "Đã ghi nhận",
                            "Hoàn thành",
                            "Đã hủy"
                        ).forEach { f ->

                            FilterChip(
                                selected = filter == f,
                                onClick = { filter = f },
                                label = { Text(f) }
                            )
                        }
                    }

                    val visible = orders.filter {
                        filter == "Tất cả" ||
                                it.status == filter
                    }

                    if (visible.isEmpty()) {
                        Text("Chưa có đơn hàng")
                    }

                    visible.forEach { o ->

                        Panel {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        detail = o
                                        go(10)
                                    }
                            ) {

                                Text(
                                    "${o.product.icon} " +
                                            o.product.name,

                                    fontWeight = FontWeight.Bold
                                )

                                Line(
                                    money(o.product.price),
                                    o.status
                                )

                                Text(
                                    if (o.status == "Đã hủy")
                                        "0đ"
                                    else
                                        "+${money(o.product.reward)}",

                                    color = Green
                                )
                            }
                        }
                    }
                }

                // ============================
                // MÀN HÌNH 11: CHI TIẾT ĐƠN HÀNG
                // ============================

                10 -> {

                    Heading("Chi tiết đơn hàng")

                    Panel {

                        Text(
                            detail.product.icon,
                            fontSize = 60.sp
                        )

                        Text(detail.product.name)
                    }

                    Line(
                        "Mã đơn hàng",
                        detail.id
                    )

                    Line(
                        "Giá gốc",
                        money(detail.product.price)
                    )

                    Line(
                        "Tỷ lệ hoàn tiền",
                        "${detail.product.rate}%"
                    )

                    Line(
                        "Tiền hoàn dự kiến",
                        money(
                            if (detail.status == "Đã hủy")
                                0L
                            else
                                detail.product.reward
                        )
                    )

                    Heading("Tiến trình đơn hàng")

                    val stages = listOf(
                        "Đơn hàng đã đặt",
                        "Đã ghi nhận",
                        "Hoàn thành",
                        "Đã hoàn tiền"
                    )

                    val reached = when (detail.status) {
                        "Hoàn thành" -> 3
                        "Đã ghi nhận" -> 1
                        else -> 0
                    }

                    stages.forEachIndexed { i, s ->

                        Text(
                            "${if (i <= reached) "●" else "○"}  $s",

                            color =
                                if (i <= reached)
                                    Green
                                else
                                    Color.Gray
                        )
                    }

                    if (detail.status == "Đã hủy") {

                        Text(
                            "Đơn hàng đã hủy",
                            color = Color.Red
                        )
                    }
                }

                // ============================
                // MÀN HÌNH 12: VÍ HOÀN TIỀN
                // ============================

                11 -> {

                    Heading("Ví hoàn tiền")

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Blue
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {

                            Text(
                                "Số dư khả dụng",
                                color = Color.White
                            )

                            Text(
                                money(balance),
                                fontSize = 32.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Button(
                                onClick = { go(12) },

                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor =
                                            Color.White,

                                        contentColor = Blue
                                    )
                            ) {
                                Text("Rút tiền")
                            }
                        }
                    }

                    Panel {

                        Text("Số tiền đang chờ")

                        Heading(
                            money(
                                orders.filter {
                                    it.status in listOf(
                                        "Đang chờ",
                                        "Đã ghi nhận"
                                    )
                                }.sumOf {
                                    it.product.reward
                                }
                            )
                        )
                    }

                    Heading("Lịch sử giao dịch")

                    history.forEach {

                        Panel {
                            Text(it)
                        }
                    }
                }

                // ============================
                // MÀN HÌNH 13: RÚT TIỀN
                // ============================

                12 -> {

                    Heading("Rút tiền")

                    Text("Chọn phương thức rút tiền")

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        listOf(
                            "Ngân hàng",
                            "Ví điện tử"
                        ).forEach { m ->

                            FilterChip(
                                selected = method == m,
                                onClick = { method = m },
                                label = { Text(m) }
                            )
                        }
                    }

                    Field(
                        bank,
                        { bank = it },

                        if (method == "Ngân hàng")
                            "Tên ngân hàng"
                        else
                            "Tên ví điện tử"
                    )

                    Field(
                        account,
                        { account = it },
                        "Số tài khoản / số điện thoại",
                        number = true
                    )

                    Field(
                        amount,
                        {
                            amount = it.filter { c ->
                                c.isDigit()
                            }
                        },
                        "Số tiền rút",
                        number = true
                    )

                    Text("Số tiền tối thiểu: 50.000đ")

                    Line(
                        "Số dư khả dụng",
                        money(balance)
                    )

                    Line(
                        "Phí giao dịch",
                        "0đ"
                    )

                    Line(
                        "Số tiền thực nhận",
                        money(amount.toLongOrNull() ?: 0L)
                    )

                    Action("Xác nhận rút tiền") {

                        val n = amount.toLongOrNull() ?: 0L

                        if (
                            n < 50000 ||
                            n > balance ||
                            account.isBlank() ||
                            bank.isBlank()
                        ) {

                            error =
                                "Kiểm tra số dư, số tiền " +
                                        "tối thiểu và tài khoản nhận."

                        } else {

                            balance -= n

                            lastAmount = n

                            history.add(
                                0,
                                "-${money(n)} • Rút tiền demo"
                            )

                            go(13)
                        }
                    }
                }

                // ============================
                // MÀN HÌNH 14: XÁC NHẬN RÚT TIỀN
                // ============================

                13 -> {

                    Text(
                        "✅",
                        fontSize = 85.sp,
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )

                    Heading(
                        "Yêu cầu rút tiền đã được gửi"
                    )

                    Text(
                        "Đây là giao dịch mô phỏng, " +
                                "không chuyển tiền thật."
                    )

                    Line(
                        "Số tiền rút",
                        money(lastAmount)
                    )

                    Line(
                        "Phương thức",
                        method
                    )

                    Line(
                        "Nơi nhận",
                        bank
                    )

                    Line(
                        "Số tài khoản",
                        account
                    )

                    Action("Về trang chủ") {
                        go(6)
                    }

                    OutlinedButton(
                        onClick = { go(11) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Xem lịch sử rút tiền")
                    }
                }

                // ============================
                // MÀN HÌNH 15: TÀI KHOẢN
                // ============================

                14 -> {

                    Heading("Tài khoản")

                    Text(
                        "👤",
                        fontSize = 75.sp,
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )

                    Heading(name)

                    Text(email)

                    listOf(
                        "Thông tin cá nhân",
                        "Tài khoản ngân hàng",
                        "Thông báo",
                        "Cài đặt",
                        "Trung tâm trợ giúp",
                        "Giới thiệu ứng dụng"
                    ).forEach { s ->

                        Panel {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {

                                        dialog = when (s) {

                                            "Thông tin cá nhân" ->
                                                "$name\n$email\n$phone"

                                            "Tài khoản ngân hàng" ->
                                                "$bank • $account"

                                            "Giới thiệu ứng dụng" ->
                                                "CashGo 1.0 – " +
                                                        "Ứng dụng hoàn tiền demo"

                                            else ->
                                                "$s – chức năng " +
                                                        "giới thiệu trong bản demo."
                                        }
                                    },

                                horizontalArrangement =
                                    Arrangement.SpaceBetween
                            ) {

                                Text(s)

                                Text("›")
                            }
                        }
                    }

                    TextButton(
                        onClick = {
                            password = ""
                            go(4)
                        }
                    ) {

                        Text(
                            "Đăng xuất",
                            color = Color.Red
                        )
                    }
                }
            }

            // Hiển thị lỗi

            if (error.isNotEmpty()) {

                Text(
                    error,
                    color = Color.Red
                )
            }
        }
    }
}
