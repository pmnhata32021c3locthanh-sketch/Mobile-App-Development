
package com.example.cashgo1.ui.screens.home
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

private val DetailBlue = Color(0xFF0879F9)

@Composable
fun OrderDetailScreen(
    onBackClick: () -> Unit = {},
    onSupportClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
    ) {

        // HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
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
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "‹",
                    fontSize = 30.sp,
                    color = Color(0xFF222222),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Chi tiết đơn hàng",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF222222)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            // TRẠNG THÁI ĐƠN HÀNG
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                Color(0xFFE8F8EF),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✓", fontSize = 25.sp, color = Color(0xFF16A05D))
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Hoàn tiền thành công",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A05D)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Đơn hàng đã được xác nhận",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "25.000 đ",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = DetailBlue
                )

                Text(
                    text = "Số tiền bạn nhận được",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // TIẾN TRÌNH HOÀN TIỀN
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(18.dp)
            ) {
                Text(
                    text = "Tiến trình hoàn tiền",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF222222)
                )

                Spacer(modifier = Modifier.height(20.dp))

                TimelineItem(
                    title = "Đã tạo đơn hàng",
                    date = "25/11/2026 - 09:30",
                    completed = true,
                    showLine = true
                )

                TimelineItem(
                    title = "Đã ghi nhận đơn hàng",
                    date = "25/11/2026 - 10:15",
                    completed = true,
                    showLine = true
                )

                TimelineItem(
                    title = "Đang xác nhận đơn hàng",
                    date = "26/11/2026 - 14:20",
                    completed = true,
                    showLine = true
                )

                TimelineItem(
                    title = "Hoàn tiền thành công",
                    date = "30/11/2026 - 16:45",
                    completed = true,
                    showLine = false
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // THÔNG TIN SẢN PHẨM
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(18.dp)
            ) {
                Text(
                    text = "Thông tin sản phẩm",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                Color(0xFFFFF1E8),
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎧", fontSize = 32.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Tai nghe Bluetooth",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = "Phân loại: Màu đen",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        Text(
                            text = "Số lượng: 1",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Nền tảng",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = "Shopee",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // CHI TIẾT TIỀN
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(18.dp)
            ) {
                Text(
                    text = "Chi tiết hoàn tiền",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                MoneyRow(
                    label = "Giá trị đơn hàng",
                    value = "500.000 đ"
                )

                Spacer(modifier = Modifier.height(12.dp))

                MoneyRow(
                    label = "Tỷ lệ hoàn tiền",
                    value = "5%"
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFFEEEEEE))
                )

                Spacer(modifier = Modifier.height(12.dp))

                MoneyRow(
                    label = "Tổng tiền hoàn",
                    value = "25.000 đ",
                    highlight = true
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // MÃ ĐƠN HÀNG
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(18.dp)
            ) {
                Text(
                    text = "Thông tin đơn hàng",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                MoneyRow(
                    label = "Mã đơn hàng",
                    value = "CG20261125001"
                )

                Spacer(modifier = Modifier.height(12.dp))

                MoneyRow(
                    label = "Ngày đặt hàng",
                    value = "25/11/2026"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // NÚT HỖ TRỢ
            Button(
                onClick = onSupportClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DetailBlue
                )
            ) {
                Text(
                    text = "Liên hệ hỗ trợ",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(
                        if (completed) Color(0xFF16A05D)
                        else Color.LightGray,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (completed) "✓" else "",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (showLine) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(45.dp)
                        .background(Color(0xFFDDE6F0))
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF333333)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = date,
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun MoneyRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )

        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlight) DetailBlue
            else Color(0xFF333333)
        )
    }
}
