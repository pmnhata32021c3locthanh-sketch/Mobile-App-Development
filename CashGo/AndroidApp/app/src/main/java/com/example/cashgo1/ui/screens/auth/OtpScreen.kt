
package com.example.cashgo1.ui.screens.auth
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val OtpBlue = Color(0xFF0879F9)

@Composable
fun OtpScreen(
    onVerify: () -> Unit = {},
    onResend: () -> Unit = {}
) {
    var otp by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 25.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(45.dp))

        Box(
            modifier = Modifier
                .size(90.dp)
                .background(Color(0xFFEAF4FF), RoundedCornerShape(25.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("🔐", fontSize = 45.sp)
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Xác minh tài khoản",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF171717),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Vui lòng nhập mã OTP gồm 6 chữ số đã được gửi đến email hoặc số điện thoại của bạn.",
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(35.dp))

        Text(
            text = "Mã xác minh OTP",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF333333)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(6) { index ->
                val digit = otp.getOrNull(index)?.toString() ?: ""

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .background(
                            Color(0xFFF7F9FC),
                            RoundedCornerShape(11.dp)
                        )
                        .border(
                            1.dp,
                            if (index == otp.length) OtpBlue else Color(0xFFE1E7EF),
                            RoundedCornerShape(11.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = digit,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222)
                    )
                }
            }
        }

        BasicTextField(
            value = otp,
            onValueChange = {
                if (it.length <= 6 && it.all { char -> char in '0'..'9' }) {
                    otp = it
                    otpError = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            textStyle = TextStyle(color = Color.Transparent)
        )

        if (otpError) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Vui lòng nhập đầy đủ 6 chữ số OTP.",
                color = Color(0xFFE53935),
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                if (otp.length == 6) {
                    otpError = false
                    onVerify()
                } else {
                    otpError = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(53.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OtpBlue
            )
        ) {
            Text(
                "Xác nhận",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Bạn chưa nhận được mã?",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(8.dp))


        Text(
            text = "Gửi lại mã OTP",
            modifier = Modifier.clickable {
                onResend()
            },
            color = OtpBlue,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
