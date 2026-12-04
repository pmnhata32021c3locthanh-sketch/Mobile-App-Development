
package com.example.cashgo1.ui.screens.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val blueTop = Color(0xFF0879F9)
    val blueBottom = Color(0xFF0063E8)

    // Tự động chuyển màn hình sau 2,5 giây
    LaunchedEffect(Unit) {
        delay(2500)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(blueTop, blueBottom)
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Logo CashGo
            Box(
                modifier = Modifier.size(140.dp),
                contentAlignment = Alignment.Center
            ) {

                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {

                    val bagPath = Path().apply {
                        moveTo(
                            size.width * 0.34f,
                            size.height * 0.36f
                        )

                        cubicTo(
                            size.width * 0.34f,
                            size.height * 0.08f,
                            size.width * 0.66f,
                            size.height * 0.08f,
                            size.width * 0.66f,
                            size.height * 0.36f
                        )
                    }

                    drawPath(
                        path = bagPath,
                        color = Color.White,
                        style = Stroke(width = 6.dp.toPx())
                    )

                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(
                            size.width * 0.19f,
                            size.height * 0.34f
                        ),
                        size = Size(
                            size.width * 0.62f,
                            size.height * 0.53f
                        ),
                        cornerRadius = CornerRadius(12.dp.toPx()),
                        style = Stroke(width = 6.dp.toPx())
                    )

                    // Đồng xu màu cam
                    drawCircle(
                        color = Color(0xFFFF9418),
                        radius = size.width * 0.18f,
                        center = Offset(
                            size.width * 0.78f,
                            size.height * 0.75f
                        )
                    )
                }

                Text(
                    text = "$",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(
                            x = (-12).dp,
                            y = (-25).dp
                        )
                )
            }

            // Tên ứng dụng
            Text(
                text = "CashGo",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold
            )

            // Slogan
            Text(
                text = "Mua sắm thông minh\nHoàn tiền dễ dàng",
                color = Color.White,
                fontSize = 16.sp,
                lineHeight = 25.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.offset(y = 12.dp)
            )
        }
    }
}
