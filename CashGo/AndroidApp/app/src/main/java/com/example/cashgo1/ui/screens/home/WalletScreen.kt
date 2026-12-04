
package com.example.cashgo1.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val WalletBlue = Color(0xFF0879F9)

private data class WalletTransaction(
    val title: String,
    val date: String,
    val amount: String,
    val status: String,
    val icon: String,
    val isIncome: Boolean
)

@Composable
fun WalletScreen(
    onHomeClick: () -> Unit = {},
    onOrdersClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onWithdrawClick: () -> Unit = {}
) {
    val transactions = listOf(
        WalletTransaction(
            "Hoàn tiền Shopee",
            "03/12/2026 - 10:30",
            "+25.000 đ",
            "Thành công",
            "🛍️",
            true
        ),
        WalletTransaction(
            "Hoàn tiền TikTok Shop",
            "02/12/2026 - 15:20",
            "+18.000 đ",
            "Thành công",
            "🎵",
            true
        ),
        WalletTransaction(
            "Rút tiền về ngân hàng",
            "01/12/2026 - 09:15",
            "-50.000 đ",
            "Thành công",
            "🏦",
            false
        ),
        WalletTransaction(
            "Hoàn tiền Shopee",
            "30/11/2026 - 14:00",
            "+32.000 đ",
            "Đang xử lý",
            "🛍️",
            true
        ),
        WalletTransaction(
            "Hoàn tiền TikTok Shop",
            "28/11/2026 - 11:45",
            "+15.000 đ",
            "Thành công",
            "🎵",
            true
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
    ) {

        // HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 20.dp)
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
        }

        // DANH SÁCH NỘI DUNG
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // THẺ SỐ DƯ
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
                        text = "Tổng số dư ví",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "125.000 đ",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Có thể rút",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = "100.000 đ",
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

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = "25.000 đ",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // NÚT RÚT TIỀN
            item {
                Button(
                    onClick = onWithdrawClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WalletBlue
                    )
                ) {
                    Text(
                        text = "💸  Rút tiền về ngân hàng",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // TIÊU ĐỀ LỊCH SỬ
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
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

            // CÁC GIAO DỊCH
            items(transactions) { transaction ->
                TransactionCard(transaction)
            }
        }

        // THANH ĐIỀU HƯỚNG
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(1.dp, Color(0xFFF0F0F0))
                .padding(vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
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
}

@Composable
private fun TransactionCard(
    transaction: WalletTransaction
) {
    val statusColor = if (transaction.status == "Thành công") {
        Color(0xFF16A05D)
    } else {
        Color(0xFFFF9800)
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
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        Color(0xFFEAF3FF),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = transaction.icon,
                    fontSize = 23.sp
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
                    text = transaction.date,
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = transaction.amount,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (transaction.isIncome) {
                    Color(0xFF16A05D)
                } else {
                    Color(0xFFE05252)
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .background(
                        statusColor.copy(alpha = 0.12f),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(
                        horizontal = 10.dp,
                        vertical = 5.dp
                    )
            ) {
                Text(
                    text = transaction.status,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor
                )
            }
        }
    }
}

@Composable
private fun WalletBottomItem(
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
            color = if (selected) WalletBlue else Color.Gray,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}
