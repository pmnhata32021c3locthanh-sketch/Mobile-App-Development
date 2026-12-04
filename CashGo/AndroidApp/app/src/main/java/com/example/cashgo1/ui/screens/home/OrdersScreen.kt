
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val OrdersBlue = Color(0xFF0879F9)

private data class OrderItem(
    val name: String,
    val date: String,
    val amount: String,
    val status: String,
    val platform: String
)

@Composable
fun OrdersScreen(
    onHomeClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onOrderClick: () -> Unit = {}
){
    var selectedTab by remember { mutableStateOf("Tất cả") }
    var searchText by remember { mutableStateOf("") }

    val tabs = listOf(
        "Tất cả",
        "Đang xử lý",
        "Thành công",
        "Đã hủy"
    )

    val orders = listOf(
        OrderItem(
            "Đơn hàng Shopee",
            "03/12/2026",
            "+25.000 đ",
            "Thành công",
            "🛍️"
        ),
        OrderItem(
            "Đơn hàng TikTok Shop",
            "02/12/2026",
            "+18.000 đ",
            "Đang xử lý",
            "🎵"
        ),
        OrderItem(
            "Đơn hàng Shopee",
            "30/11/2026",
            "+32.000 đ",
            "Thành công",
            "🛍️"
        ),
        OrderItem(
            "Đơn hàng TikTok Shop",
            "28/11/2026",
            "+15.000 đ",
            "Đã hủy",
            "🎵"
        ),
        OrderItem(
            "Đơn hàng Shopee",
            "25/11/2026",
            "+12.000 đ",
            "Đang xử lý",
            "🛍️"
        )
    )

    val filteredOrders = orders.filter { order ->
        val matchesTab = selectedTab == "Tất cả" ||
                order.status == selectedTab

        val matchesSearch = order.name.contains(
            searchText,
            ignoreCase = true
        )

        matchesTab && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFD))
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

            Spacer(modifier = Modifier.height(18.dp))

            // SEARCH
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
                verticalAlignment = Alignment.CenterVertically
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

        // TABS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(
                    horizontal = 12.dp,
                    vertical = 12.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween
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
                        color = if (selected) Color.White
                        else Color(0xFF666666)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ORDER COUNT
        Text(
            text = "${filteredOrders.size} đơn hàng",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF333333),
            modifier = Modifier.padding(
                horizontal = 20.dp,
                vertical = 6.dp
            )
        )

        // ORDER LIST
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredOrders) { order ->
                OrderCard(
                    order = order,
                    onClick = onOrderClick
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
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "📦",
                                fontSize = 42.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Không tìm thấy đơn hàng",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // BOTTOM NAVIGATION
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(
                    1.dp,
                    Color(0xFFF0F0F0)
                )
                .padding(vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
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

@Composable
private fun OrderCard(
    order: OrderItem,
    onClick: () -> Unit
) {
    val statusColor = when (order.status) {
        "Thành công" -> Color(0xFF16A05D)
        "Đang xử lý" -> Color(0xFFFF9800)
        else -> Color(0xFFE05252)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        Color(0xFFEAF3FF),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = order.platform,
                    fontSize = 24.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = order.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF222222)
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = order.date,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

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
                    text = order.status,
                    fontSize = 10.sp,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tiền hoàn dự kiến",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Text(
                text = order.amount,
                fontSize = 15.sp,
                color = OrdersBlue,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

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
            color = if (selected) OrdersBlue else Color.Gray,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}
