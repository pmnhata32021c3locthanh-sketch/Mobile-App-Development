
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
    import androidx.compose.ui.graphics.graphicsLayer
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp

    private val CashGoBlue = Color(0xFF0879F9)

    @Composable
    fun Onboarding1Screen(
        onContinue: () -> Unit = {}
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Hình minh họa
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

                // Điện thoại
                Box(
                    modifier = Modifier
                        .size(width = 205.dp, height = 265.dp)
                        .graphicsLayer {
                            rotationZ = -10f
                        }
                        .background(Color.White, RoundedCornerShape(28.dp))
                        .border(
                            5.dp,
                            Color(0xFF1685FF),
                            RoundedCornerShape(28.dp)
                        )
                        .padding(13.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "CashGo",
                            color = CashGoBlue,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(27.dp)
                                .background(
                                    Color(0xFFF1F5FA),
                                    RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = "Tìm kiếm sản phẩm...",
                                color = Color.Gray,
                                fontSize = 9.sp
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppIcon("S", Color(0xFFEE4938))
                            AppIcon("T", Color.Black)
                            AppIcon("C", CashGoBlue)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(85.dp)
                                .background(
                                    Color(0xFFF0F6FF),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🛍️", fontSize = 43.sp)
                        }
                    }
                }

                Coin(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 5.dp, y = 25.dp),
                    coinSize = 48
                )

                Coin(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-15).dp, y = 65.dp),
                    coinSize = 42
                )

                Coin(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-10).dp, y = (-35).dp),
                    coinSize = 55
                )
            }

            // Tiêu đề
            Text(
                text = "Mua sắm qua CashGo",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF171717),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(13.dp))

            // Mô tả
            Text(
                text = "Dán link sản phẩm Shopee\nhoặc TikTok Shop để nhận hoàn tiền.",
                fontSize = 15.sp,
                lineHeight = 23.sp,
                color = Color(0xFF666666),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Chỉ báo trang
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == 0) 9.dp else 7.dp)
                            .background(
                                if (index == 0) CashGoBlue
                                else Color(0xFFD9E2ED),
                                CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            // Nút tiếp tục
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CashGoBlue
                )
            ) {
                Text(
                    text = "Tiếp tục",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    @Composable
    private fun AppIcon(
        name: String,
        color: Color
    ) {
        Box(
            modifier = Modifier
                .size(35.dp)
                .background(color, RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    @Composable
    private fun Coin(
        modifier: Modifier = Modifier,
        coinSize: Int
    ) {
        Box(
            modifier = modifier
                .size(coinSize.dp)
                .background(Color(0xFFFFB52E), CircleShape)
                .border(3.dp, Color(0xFFFFD36A), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$",
                fontSize = (coinSize / 2).sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
    }
