
package com.example.cashgo1.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    var showLogoutDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("Cá nhân") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBackground)
    ) {

        // HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Hồ sơ cá nhân",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = ProfileDark,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "⚙",
                fontSize = 23.sp,
                color = ProfileDark
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            // USER INFORMATION CARD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(18.dp))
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
                        text = "Nguyễn Văn A",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfileDark
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "nguyenvana@email.com",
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
                    fontSize = 21.sp,
                    color = ProfileBlue,
                    modifier = Modifier.clickable {
                        selectedTab = "Chỉnh sửa hồ sơ"
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ACCOUNT
            Text(
                text = "TÀI KHOẢN",
                fontSize = 12.sp,
                color = ProfileGray,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp)
            ) {
                ProfileMenuItem(
                    icon = "👤",
                    title = "Thông tin cá nhân",
                    onClick = {
                        selectedTab = "Thông tin cá nhân"
                    }
                )

                HorizontalDivider(color = Color(0xFFF0F2F5))

                ProfileMenuItem(
                    icon = "🏦",
                    title = "Tài khoản ngân hàng",
                    onClick = {
                        selectedTab = "Tài khoản ngân hàng"
                    }
                )

                HorizontalDivider(color = Color(0xFFF0F2F5))

                ProfileMenuItem(
                    icon = "🔔",
                    title = "Thông báo",
                    onClick = {
                        selectedTab = "Thông báo"
                    }
                )

                HorizontalDivider(color = Color(0xFFF0F2F5))

                ProfileMenuItem(
                    icon = "🔒",
                    title = "Bảo mật tài khoản",
                    onClick = {
                        selectedTab = "Bảo mật tài khoản"
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SUPPORT
            Text(
                text = "HỖ TRỢ",
                fontSize = 12.sp,
                color = ProfileGray,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp)
            ) {
                ProfileMenuItem(
                    icon = "💬",
                    title = "Trung tâm hỗ trợ",
                    onClick = {
                        selectedTab = "Trung tâm hỗ trợ"
                    }
                )

                HorizontalDivider(color = Color(0xFFF0F2F5))

                ProfileMenuItem(
                    icon = "📄",
                    title = "Điều khoản và chính sách",
                    onClick = {
                        selectedTab = "Điều khoản và chính sách"
                    }
                )

                HorizontalDivider(color = Color(0xFFF0F2F5))

                ProfileMenuItem(
                    icon = "ℹ️",
                    title = "Về CashGo",
                    onClick = {
                        selectedTab = "Về CashGo"
                    }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // LOGOUT
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .clickable {
                        showLogoutDialog = true
                    }
                    .padding(17.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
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

            Spacer(modifier = Modifier.height(12.dp))
        }

        // BOTTOM NAVIGATION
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
                onClick = {}
            )
        }
    }

    // LOGOUT DIALOG
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {
                Text("Đăng xuất")
            },
            text = {
                Text("Bạn có chắc chắn muốn đăng xuất khỏi CashGo?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(
                        "Đăng xuất",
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
                        "Hủy",
                        color = ProfileBlue
                    )
                }
            }
        )
    }
}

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
            color = if (selected) ProfileBlue else ProfileGray
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = title,
            fontSize = 10.sp,
            color = if (selected) ProfileBlue else ProfileGray,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}
