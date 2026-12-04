package com.example.cashgo1.ui.screens.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

private val ProfileBlue = Color(0xFF246BFD)
private val ProfileDark = Color(0xFF172B4D)
private val ProfileGray = Color(0xFF8993A4)
private val ProfileBackground = Color(0xFFF5F7FB)

@Composable
fun ProfileScreen(
    onHomeClick: () -> Unit = {},
    onOrdersClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }

    val preferences = remember {
        context.getSharedPreferences(
            "cashgo_settings",
            Context.MODE_PRIVATE
        )
    }

    var selectedTab by remember {
        mutableStateOf("Cá nhân")
    }

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    var userName by remember {
        mutableStateOf(
            auth.currentUser?.displayName
                ?.takeIf { it.isNotBlank() }
                ?: "Thành viên CashGo"
        )
    }

    val userEmail = auth.currentUser?.email.orEmpty()

    var editName by remember {
        mutableStateOf(userName)
    }

    var message by remember {
        mutableStateOf("")
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var orderNotification by remember {
        mutableStateOf(
            preferences.getBoolean("order_notification", true)
        )
    }

    var cashbackNotification by remember {
        mutableStateOf(
            preferences.getBoolean("cashback_notification", true)
        )
    }

    var promotionNotification by remember {
        mutableStateOf(
            preferences.getBoolean("promotion_notification", false)
        )
    }

    fun openPage(page: String) {
        message = ""
        editName = userName
        selectedTab = page
    }

    BackHandler(enabled = selectedTab != "Cá nhân") {
        selectedTab = "Cá nhân"
        message = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBackground)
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
            verticalAlignment = Alignment.CenterVertically
        ) {

            if (selectedTab != "Cá nhân") {
                Text(
                    text = "‹",
                    fontSize = 32.sp,
                    color = ProfileDark,
                    modifier = Modifier
                        .clickable {
                            openPage("Cá nhân")
                        }
                        .padding(end = 18.dp)
                )
            }

            Text(
                text = if (selectedTab == "Cá nhân") {
                    "Hồ sơ cá nhân"
                } else {
                    selectedTab
                },
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = ProfileDark,
                modifier = Modifier.weight(1f)
            )

            if (selectedTab == "Cá nhân") {
                Text(
                    text = "⚙",
                    fontSize = 25.sp,
                    color = ProfileDark,
                    modifier = Modifier.clickable {
                        openPage("Cài đặt")
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {

            Spacer(modifier = Modifier.height(18.dp))

            when (selectedTab) {

                // TRANG HỒ SƠ CHÍNH
                "Cá nhân" -> {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White,
                                RoundedCornerShape(18.dp)
                            )
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .background(
                                    Color(0xFFE5EEFF),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "👤",
                                fontSize = 34.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = userName,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProfileDark
                            )

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = userEmail.ifBlank {
                                    "Chưa có email"
                                },
                                fontSize = 12.sp,
                                color = ProfileGray
                            )

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = "Thành viên CashGo",
                                fontSize = 12.sp,
                                color = ProfileBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Text(
                            text = "✎",
                            fontSize = 23.sp,
                            color = ProfileBlue,
                            modifier = Modifier
                                .clickable {
                                    openPage("Chỉnh sửa hồ sơ")
                                }
                                .padding(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    ProfileSectionTitle("TÀI KHOẢN")

                    ProfileCard {

                        ProfileMenuItem(
                            icon = "👤",
                            title = "Thông tin cá nhân",
                            onClick = {
                                openPage("Thông tin cá nhân")
                            }
                        )

                        ProfileDivider()

                        ProfileMenuItem(
                            icon = "🏦",
                            title = "Tài khoản ngân hàng",
                            onClick = {
                                openPage("Tài khoản ngân hàng")
                            }
                        )

                        ProfileDivider()

                        ProfileMenuItem(
                            icon = "🔔",
                            title = "Thông báo",
                            onClick = {
                                openPage("Thông báo")
                            }
                        )

                        ProfileDivider()

                        ProfileMenuItem(
                            icon = "🔒",
                            title = "Bảo mật tài khoản",
                            onClick = {
                                openPage("Bảo mật tài khoản")
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    ProfileSectionTitle("HỖ TRỢ")

                    ProfileCard {

                        ProfileMenuItem(
                            icon = "💬",
                            title = "Trung tâm hỗ trợ",
                            onClick = {
                                openPage("Trung tâm hỗ trợ")
                            }
                        )

                        ProfileDivider()

                        ProfileMenuItem(
                            icon = "📄",
                            title = "Điều khoản và chính sách",
                            onClick = {
                                openPage("Điều khoản và chính sách")
                            }
                        )

                        ProfileDivider()

                        ProfileMenuItem(
                            icon = "ℹ️",
                            title = "Về CashGo",
                            onClick = {
                                openPage("Về CashGo")
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                showLogoutDialog = true
                            }
                            .padding(17.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "↪",
                            color = Color(0xFFE05252),
                            fontSize = 20.sp
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "Đăng xuất",
                            color = Color(0xFFE05252),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // THÔNG TIN CÁ NHÂN
                "Thông tin cá nhân" -> {

                    ProfileCard {

                        ProfileInformation(
                            label = "Họ và tên",
                            value = userName
                        )

                        ProfileDivider()

                        ProfileInformation(
                            label = "Email",
                            value = userEmail.ifBlank {
                                "Chưa có email"
                            }
                        )

                        ProfileDivider()

                        ProfileInformation(
                            label = "Trạng thái email",
                            value = if (
                                auth.currentUser?.isEmailVerified == true
                            ) {
                                "Đã xác minh"
                            } else {
                                "Chưa xác minh"
                            }
                        )

                        ProfileDivider()

                        ProfileInformation(
                            label = "Loại tài khoản",
                            value = "Thành viên CashGo"
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    ProfileActionButton(
                        title = "Chỉnh sửa thông tin",
                        onClick = {
                            openPage("Chỉnh sửa hồ sơ")
                        }
                    )
                }

                // CHỈNH SỬA HỒ SƠ
                "Chỉnh sửa hồ sơ" -> {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .background(
                                    Color(0xFFE5EEFF),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "👤",
                                fontSize = 52.sp
                            )
                        }
                    }

                    OutlinedTextField(
                        value = editName,
                        onValueChange = {
                            editName = it
                            message = ""
                        },
                        label = {
                            Text("Họ và tên")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = userEmail,
                        onValueChange = {},
                        label = {
                            Text("Email")
                        },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Email được lấy từ tài khoản đăng nhập.",
                        fontSize = 12.sp,
                        color = ProfileGray
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    ProfileActionButton(
                        title = if (isSaving) {
                            "Đang lưu..."
                        } else {
                            "Lưu thay đổi"
                        },
                        enabled = !isSaving,
                        onClick = {

                            val newName = editName.trim()
                            val user = auth.currentUser

                            if (newName.isBlank()) {

                                message = "Vui lòng nhập họ và tên"

                            } else if (newName.length > 80) {

                                message = "Tên không được quá 80 ký tự"

                            } else if (user == null) {

                                message = "Bạn chưa đăng nhập"

                            } else {

                                isSaving = true
                                message = ""

                                val updates =
                                    UserProfileChangeRequest.Builder()
                                        .setDisplayName(newName)
                                        .build()

                                user.updateProfile(updates)
                                    .addOnCompleteListener { task ->

                                        isSaving = false

                                        if (task.isSuccessful) {

                                            userName = newName
                                            selectedTab = "Cá nhân"
                                            message = "Đã lưu thông tin thành công"

                                        } else {

                                            message = "Không thể lưu thông tin. Vui lòng thử lại."
                                        }
                                    }
                            }
                        }
                    )
                }

                // TÀI KHOẢN NGÂN HÀNG
                "Tài khoản ngân hàng" -> {

                    ProfileCard {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = "🏦",
                                fontSize = 55.sp
                            )

                            Spacer(modifier = Modifier.height(15.dp))

                            Text(
                                text = "Chưa liên kết ngân hàng",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProfileDark
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Chức năng liên kết ngân hàng đang được phát triển.",
                                color = ProfileGray,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    ProfileActionButton(
                        title = "Thêm tài khoản ngân hàng",
                        onClick = {
                            message = "Chưa có dịch vụ xác minh và liên kết ngân hàng."
                        }
                    )
                }

                // THÔNG BÁO
                "Thông báo" -> {

                    ProfileCard {

                        ProfileSwitchItem(
                            title = "Thông báo đơn hàng",
                            description = "Cập nhật trạng thái đơn hàng",
                            checked = orderNotification,
                            onCheckedChange = {
                                orderNotification = it

                                preferences.edit()
                                    .putBoolean(
                                        "order_notification",
                                        it
                                    )
                                    .apply()
                            }
                        )

                        ProfileDivider()

                        ProfileSwitchItem(
                            title = "Thông báo hoàn tiền",
                            description = "Cập nhật trạng thái hoàn tiền",
                            checked = cashbackNotification,
                            onCheckedChange = {
                                cashbackNotification = it

                                preferences.edit()
                                    .putBoolean(
                                        "cashback_notification",
                                        it
                                    )
                                    .apply()
                            }
                        )

                        ProfileDivider()

                        ProfileSwitchItem(
                            title = "Thông báo khuyến mãi",
                            description = "Ưu đãi và chương trình mới",
                            checked = promotionNotification,
                            onCheckedChange = {
                                promotionNotification = it

                                preferences.edit()
                                    .putBoolean(
                                        "promotion_notification",
                                        it
                                    )
                                    .apply()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Tùy chọn được lưu trên thiết bị. Dịch vụ gửi thông báo chưa được kết nối.",
                        fontSize = 12.sp,
                        color = ProfileGray
                    )
                }

                // BẢO MẬT TÀI KHOẢN
                "Bảo mật tài khoản" -> {

                    val hasPassword =
                        auth.currentUser?.providerData?.any {
                            it.providerId == "password"
                        } == true

                    ProfileCard {

                        ProfileInformation(
                            label = "Email đăng nhập",
                            value = userEmail.ifBlank {
                                "Chưa đăng nhập"
                            }
                        )

                        ProfileDivider()

                        ProfileMenuItem(
                            icon = "🔑",
                            title = "Đặt lại mật khẩu",
                            onClick = {

                                if (userEmail.isBlank()) {

                                    message = "Không tìm thấy email tài khoản"

                                } else if (!hasPassword) {

                                    message = "Tài khoản này không đăng nhập bằng mật khẩu. Hãy quản lý bảo mật tại nhà cung cấp đăng nhập."

                                } else {

                                    auth.sendPasswordResetEmail(userEmail)
                                        .addOnCompleteListener { task ->

                                            message = if (task.isSuccessful) {
                                                "Đã gửi email đặt lại mật khẩu"
                                            } else {
                                                "Không thể gửi email. Vui lòng thử lại."
                                            }
                                        }
                                }
                            }
                        )

                        ProfileDivider()

                        ProfileMenuItem(
                            icon = "✉",
                            title = "Xác minh email",
                            onClick = {

                                val user = auth.currentUser

                                if (user == null) {

                                    message = "Bạn chưa đăng nhập"

                                } else if (user.isEmailVerified) {

                                    message = "Email đã được xác minh"

                                } else {

                                    user.sendEmailVerification()
                                        .addOnCompleteListener { task ->

                                            message = if (task.isSuccessful) {
                                                "Đã gửi email xác minh"
                                            } else {
                                                "Không thể gửi email xác minh"
                                            }
                                        }
                                }
                            }
                        )
                    }
                }

                // TRUNG TÂM HỖ TRỢ
                "Trung tâm hỗ trợ" -> {

                    Text(
                        text = "Câu hỏi thường gặp",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfileDark
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    ProfileFaq(
                        question = "CashGo hoạt động như thế nào?",
                        answer = "CashGo được phát triển để hỗ trợ mua sắm và theo dõi hoàn tiền từ các nền tảng liên kết."
                    )

                    ProfileFaq(
                        question = "Tại sao chưa nhận được tiền hoàn?",
                        answer = "Tiền hoàn phụ thuộc vào việc xác nhận đơn hàng và điều kiện của đối tác. Hệ thống đang được phát triển."
                    )

                    ProfileFaq(
                        question = "CashGo hỗ trợ nền tảng nào?",
                        answer = "Ứng dụng đang hướng đến tích hợp Shopee và TikTok Shop."
                    )

                    ProfileFaq(
                        question = "Làm sao để rút tiền?",
                        answer = "Chức năng rút tiền thật chưa được triển khai."
                    )

                    ProfileFaq(
                        question = "Làm sao để liên hệ hỗ trợ?",
                        answer = "Thông tin liên hệ chính thức sẽ được nhóm phát triển cập nhật."
                    )
                }

                // ĐIỀU KHOẢN
                "Điều khoản và chính sách" -> {

                    ProfileCard {

                        Column(
                            modifier = Modifier.padding(vertical = 18.dp)
                        ) {

                            Text(
                                text = "Điều khoản sử dụng",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProfileDark
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = """
                                    BẢN DỰ THẢO

                                    1. CashGo là ứng dụng đang được phát triển phục vụ đồ án học tập.

                                    2. Người dùng cần cung cấp thông tin tài khoản chính xác.

                                    3. Không chia sẻ mật khẩu hoặc mã xác thực với người khác.

                                    4. Chức năng hoàn tiền phụ thuộc vào điều kiện và xác nhận của đối tác.

                                    5. Các chức năng thanh toán và liên kết ngân hàng chưa được cung cấp chính thức.

                                    6. Chính sách bảo mật và điều khoản chính thức sẽ được cập nhật trước khi phát hành.
                                """.trimIndent(),
                                fontSize = 14.sp,
                                lineHeight = 23.sp,
                                color = ProfileDark
                            )
                        }
                    }
                }

                // VỀ CASHGO
                "Về CashGo" -> {

                    ProfileCard {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 25.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .background(
                                        ProfileBlue,
                                        RoundedCornerShape(22.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "CG",
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = "CashGo",
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProfileDark
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Bản phát triển",
                                color = ProfileGray,
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "Ứng dụng mua sắm hoàn tiền",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = ProfileDark
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "CashGo hướng đến việc hỗ trợ người dùng mua sắm trực tuyến và quản lý thông tin hoàn tiền thuận tiện.",
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                color = ProfileGray
                            )
                        }
                    }
                }

                // CÀI ĐẶT
                "Cài đặt" -> {

                    ProfileCard {

                        ProfileMenuItem(
                            icon = "👤",
                            title = "Chỉnh sửa hồ sơ",
                            onClick = {
                                openPage("Chỉnh sửa hồ sơ")
                            }
                        )

                        ProfileDivider()

                        ProfileMenuItem(
                            icon = "🔔",
                            title = "Cài đặt thông báo",
                            onClick = {
                                openPage("Thông báo")
                            }
                        )

                        ProfileDivider()

                        ProfileMenuItem(
                            icon = "🔒",
                            title = "Bảo mật tài khoản",
                            onClick = {
                                openPage("Bảo mật tài khoản")
                            }
                        )

                        ProfileDivider()

                        ProfileInformation(
                            label = "Ngôn ngữ",
                            value = "Tiếng Việt"
                        )

                        ProfileDivider()

                        ProfileMenuItem(
                            icon = "ℹ️",
                            title = "Về ứng dụng",
                            onClick = {
                                openPage("Về CashGo")
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    ProfileActionButton(
                        title = "Đăng xuất",
                        buttonColor = Color(0xFFE05252),
                        onClick = {
                            showLogoutDialog = true
                        }
                    )
                }
            }

            // THÔNG BÁO KẾT QUẢ
            if (message.isNotBlank()) {

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFFE5EEFF),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = message,
                        color = ProfileDark,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "✕",
                        color = ProfileGray,
                        modifier = Modifier
                            .clickable {
                                message = ""
                            }
                            .padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // THANH ĐIỀU HƯỚNG
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {

            ProfileBottomItem(
                icon = "⌂",
                title = "Trang chủ",
                selected = false,
                onClick = onHomeClick
            )

            ProfileBottomItem(
                icon = "▤",
                title = "Đơn hàng",
                selected = false,
                onClick = onOrdersClick
            )

            ProfileBottomItem(
                icon = "▣",
                title = "Ví tiền",
                selected = false,
                onClick = onWalletClick
            )

            ProfileBottomItem(
                icon = "♙",
                title = "Tài khoản",
                selected = true,
                onClick = {
                    openPage("Cá nhân")
                }
            )
        }
    }

    // XÁC NHẬN ĐĂNG XUẤT
    if (showLogoutDialog) {

        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {
                Text("Đăng xuất")
            },
            text = {
                Text(
                    "Bạn có chắc chắn muốn đăng xuất khỏi CashGo?"
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        showLogoutDialog = false

                        auth.signOut()

                        onLogout()
                    }
                ) {
                    Text(
                        text = "Đăng xuất",
                        color = Color(0xFFE05252)
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text(
                        text = "Hủy",
                        color = ProfileBlue
                    )
                }
            }
        )
    }
}

// TIÊU ĐỀ NHÓM
@Composable
private fun ProfileSectionTitle(
    title: String
) {

    Text(
        text = title,
        fontSize = 12.sp,
        color = ProfileGray,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(10.dp))
}

// KHUNG NỘI DUNG
@Composable
private fun ProfileCard(
    content: @Composable ColumnScope.() -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 16.dp),
        content = content
    )
}

// ĐƯỜNG PHÂN CÁCH
@Composable
private fun ProfileDivider() {

    HorizontalDivider(
        color = Color(0xFFF0F2F5)
    )
}

// NÚT MENU
@Composable
private fun ProfileMenuItem(
    icon: String,
    title: String,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            }
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = icon,
            fontSize = 19.sp,
            modifier = Modifier.width(38.dp)
        )

        Text(
            text = title,
            fontSize = 14.sp,
            color = ProfileDark,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = "›",
            fontSize = 23.sp,
            color = ProfileGray
        )
    }
}

// HIỂN THỊ THÔNG TIN
@Composable
private fun ProfileInformation(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp)
    ) {

        Text(
            text = label,
            fontSize = 12.sp,
            color = ProfileGray
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = value,
            fontSize = 15.sp,
            color = ProfileDark,
            fontWeight = FontWeight.Medium
        )
    }
}

// NÚT HÀNH ĐỘNG
@Composable
private fun ProfileActionButton(
    title: String,
    buttonColor: Color = ProfileBlue,
    enabled: Boolean = true,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor
        )
    ) {

        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// CÔNG TẮC THÔNG BÁO
@Composable
private fun ProfileSwitchItem(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = ProfileDark
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = description,
                fontSize = 12.sp,
                color = ProfileGray
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = ProfileBlue
            )
        )
    }
}

// CÂU HỎI THƯỜNG GẶP
@Composable
private fun ProfileFaq(
    question: String,
    answer: String
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(12.dp)
            )
            .clickable {
                expanded = !expanded
            }
            .padding(16.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = question,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = ProfileDark,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = if (expanded) "−" else "+",
                fontSize = 23.sp,
                color = ProfileBlue
            )
        }

        if (expanded) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = answer,
                fontSize = 13.sp,
                lineHeight = 21.sp,
                color = ProfileGray
            )
        }
    }

    Spacer(modifier = Modifier.height(10.dp))
}

// NÚT THANH ĐIỀU HƯỚNG
@Composable
private fun ProfileBottomItem(
    icon: String,
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier.clickable {
            onClick()
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = icon,
            fontSize = 21.sp,
            color = if (selected) {
                ProfileBlue
            } else {
                ProfileGray
            }
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = title,
            fontSize = 10.sp,
            color = if (selected) {
                ProfileBlue
            } else {
                ProfileGray
            },
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}
