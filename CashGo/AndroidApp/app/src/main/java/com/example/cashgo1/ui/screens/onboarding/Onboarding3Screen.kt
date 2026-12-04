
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

    private val CashGoBlue3 = Color(0xFF0879F9)

    @Composable
    fun Onboarding3Screen(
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
                        .border(4.dp, CashGoBlue3, RoundedCornerShape(24.dp))
                        .padding(15.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Ưu đãi dành cho bạn",
                        color = CashGoBlue3,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .background(Color(0xFFFFF4DF), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎁", fontSize = 55.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "Ưu đãi đặc biệt",
                        color = Color(0xFF333333),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFEAF4FF), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                "Hoàn tiền",
                                color = CashGoBlue3,
                                fontSize = 10.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFFF0E5), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                "Giảm giá",
                                color = Color(0xFFE87924),
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Coin3(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 5.dp, y = 35.dp),
                    size = 48
                )

                Coin3(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-10).dp, y = 65.dp),
                    size = 42
                )

                Coin3(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-5).dp, y = (-35).dp),
                    size = 55
                )
            }

            Text(
                text = "Mua sắm thông minh, nhận ưu đãi",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF171717),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(13.dp))

            Text(
                text = "Khám phá nhiều ưu đãi hấp dẫn và tận hưởng trải nghiệm mua sắm tiết kiệm cùng CashGo.",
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
                            .size(if (index == 2) 9.dp else 7.dp)
                            .background(
                                if (index == 2) CashGoBlue3 else Color(0xFFD9E2ED),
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
                    containerColor = CashGoBlue3
                )
            ) {
                Text(
                    "Bắt đầu ngay",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    @Composable
    private fun Coin3(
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
