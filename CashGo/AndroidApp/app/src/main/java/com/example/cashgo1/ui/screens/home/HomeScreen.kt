package com.example.cashgo1.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashgo1.data.AffiliateService

private val HomeBlue = Color(0xFF0879F9)

@Composable
fun HomeScreen(
    onProfileClick: () -> Unit = {},
    onOrdersClick: () -> Unit = {},
    onWalletClick: () -> Unit = {}
) {
    var productLink by remember { mutableStateOf("") }
    var affiliateLink by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var platformName by remember { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }

    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(18.dp))

            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Xin chào!",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = "Chào mừng đến CashGo",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            Color(0xFFEAF3FF),
                            CircleShape
                        )
                        .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("👤", fontSize = 22.sp)
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // THẺ TỔNG TIỀN HOÀN
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        HomeBlue,
                        RoundedCornerShape(18.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Tổng tiền hoàn",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "125.000 đ",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Tiếp tục mua sắm để nhận thêm hoàn tiền nhé!",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // MUA SẮM HOÀN TIỀN
            Text(
                text = "Mua sắm hoàn tiền",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF222222)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Ô NHẬP LINK SẢN PHẨM
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(
                        Color(0xFFF5F7FA),
                        RoundedCornerShape(10.dp)
                    )
                    .border(
                        1.dp,
                        Color(0xFFE1E7EF),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                BasicTextField(
                    value = productLink,
                    onValueChange = {
                        productLink = it
                        affiliateLink = ""
                        errorMessage = ""
                        copied = false
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 12.sp,
                        color = Color(0xFF222222)
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (productLink.isEmpty()) {
                                Text(
                                    text = "Dán link Shopee hoặc TikTok Shop...",
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }

                            innerTextField()
                        }
                    }
                )

                Spacer(modifier = Modifier.size(8.dp))

                // NÚT DÁN LINK
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            Color(0xFFE4F0FF),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            val copiedText =
                                clipboardManager.getText()
                                    ?.text.orEmpty()

                            if (copiedText.isNotBlank()) {
                                productLink = copiedText
                                affiliateLink = ""
                                errorMessage = ""
                                copied = false
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📋",
                        fontSize = 19.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // NÚT CHUYỂN ĐỔI LINK
            Button(
                onClick = {

                    affiliateLink = ""
                    errorMessage = ""
                    platformName = ""
                    copied = false

                    val inputLink = productLink.trim()

                    if (inputLink.isBlank()) {
                        errorMessage =
                            "Vui lòng nhập link sản phẩm"
                    } else {

                        platformName =
                            AffiliateService.detectPlatform(inputLink)

                        if (platformName == "INVALID") {

                            errorMessage =
                                "Link Shopee hoặc TikTok không hợp lệ"

                        } else {

                            affiliateLink =
                                AffiliateService.convertLink(inputLink)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeBlue
                )
            ) {
                Text(
                    text = "Kiểm tra hoàn tiền",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // THÔNG BÁO LỖI
            if (errorMessage.isNotEmpty()) {

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = errorMessage,
                    color = Color.Red,
                    fontSize = 13.sp
                )
            }

            // KẾT QUẢ CHUYỂN ĐỔI LINK
            if (affiliateLink.isNotEmpty()) {

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFFEAF3FF),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(16.dp)
                ) {

                    Text(
                        text = "✓ Chuyển đổi thành công (Demo)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF16A05D)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Nền tảng: $platformName",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF222222)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Link Affiliate mô phỏng:",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = affiliateLink,
                            fontSize = 13.sp,
                            color = HomeBlue
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // SAO CHÉP LINK AFF
                    Button(
                        onClick = {
                            clipboardManager.setText(
                                AnnotatedString(affiliateLink)
                            )

                            copied = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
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

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Link demo, chưa phát sinh hoa hồng thật.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // NỀN TẢNG MUA SẮM
            Text(
                text = "Nền tảng mua sắm",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF222222)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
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

            Spacer(modifier = Modifier.height(26.dp))

            // ĐƠN HÀNG GẦN ĐÂY
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Đơn hàng gần đây",
                    fontSize = 18.sp,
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

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFF5F7FA),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text("🛍️", fontSize = 28.sp)

                    Spacer(modifier = Modifier.size(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Đơn hàng Shopee",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Hoàn tiền thành công",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Text(
                        text = "+25.000 đ",
                        fontSize = 13.sp,
                        color = Color(0xFF16A05D),
                        fontWeight = FontWeight.Bold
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
                .border(1.dp, Color(0xFFF0F0F0))
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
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

@Composable
fun ShoppingPlatform(
    name: String,
    icon: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .background(
                Color(0xFFF5F7FA),
                RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = icon,
            fontSize = 30.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = name,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )
    }
}

@Composable
fun BottomItem(
    icon: String,
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = icon,
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = 11.sp,
            color = if (selected) HomeBlue else Color.Gray,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}
