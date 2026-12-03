
package com.example.cashgo1.ui.screens.onboarding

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CashGoBlue2 = Color(0xFF0879F9)

@Composable
fun Onboarding2Screen(
    onContinue: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(390.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .background(Color(0xFFF0F7FF), CircleShape)
            )

            Column(
                modifier = Modifier
                    .size(width = 220.dp, height = 265.dp)
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .border(4.dp, CashGoBlue2, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Ví CashGo",
                    color = CashGoBlue2,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(15.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(85.dp)
                        .background(Color(0xFFEAF4FF), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("💰", fontSize = 48.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Tiền hoàn lại",
                    color = Color.Gray,
                    fontSize = 12.sp
                )

                Text(
                    "125.000 đ",
                    color = CashGoBlue2,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(Color(0xFFE8F8EF), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "✓ Đã hoàn tiền thành công",
                        color = Color(0xFF219653),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Coin2(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = 5.dp, y = 35.dp),
                size = 48
            )

            Coin2(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-10).dp, y = 65.dp),
                size = 42
            )

            Coin2(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-5).dp, y = (-35).dp),
                size = 55
            )
        }

        Text(
            text = "Theo dõi hoàn tiền dễ dàng",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF171717),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(13.dp))

        Text(
            text = "Theo dõi trạng thái đơn hàng và số tiền hoàn lại ngay trên CashGo.",
            fontSize = 15.sp,
            lineHeight = 23.sp,
            color = Color(0xFF666666),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .size(if (index == 1) 9.dp else 7.dp)
                        .background(
                            if (index == 1) CashGoBlue2 else Color(0xFFD9E2ED),
                            CircleShape
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CashGoBlue2
            )
        ) {
            Text(
                "Tiếp tục",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun Coin2(
    modifier: Modifier = Modifier,
    size: Int
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .background(Color(0xFFFFB52E), CircleShape)
            .border(3.dp, Color(0xFFFFD36A), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "$",
            fontSize = (size / 2).sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
    }
}
