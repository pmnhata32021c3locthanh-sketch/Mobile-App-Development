
package com.example.cashgo1.ui.screens.auth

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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ForgotBlue = Color(0xFF0879F9)

@Composable
fun ForgotPasswordScreen(
    onSendCode: () -> Unit = {},
    onBackToLogin: () -> Unit = {}
) {
    var emailOrPhone by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 25.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Nút quay lại
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                modifier = Modifier.clickable {
                    onBackToLogin()
                },
                color = ForgotBlue,
                fontSize = 35.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "Quay lại đăng nhập",
                modifier = Modifier.clickable {
                    onBackToLogin()
                },
                color = ForgotBlue,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(55.dp))

        // Biểu tượng chìa khóa
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(
                    Color(0xFFEAF4FF),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("🔑", fontSize = 48.sp)
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Quên mật khẩu?",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF171717),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Đừng lo lắng! Hãy nhập email hoặc số điện thoại đã đăng ký. Chúng tôi sẽ gửi mã xác minh để bạn đặt lại mật khẩu.",
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(38.dp))

        Text(
            text = "Email hoặc số điện thoại",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF333333)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Ô nhập email hoặc số điện thoại
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(
                    Color(0xFFF7F9FC),
                    RoundedCornerShape(11.dp)
                )
                .border(
                    1.dp,
                    Color(0xFFE1E7EF),
                    RoundedCornerShape(11.dp)
                )
                .padding(horizontal = 15.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = emailOrPhone,
                onValueChange = {
                    emailOrPhone = it
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState ->
                        if (focusState.isFocused) {
                            keyboardController?.show()
                        }
                    },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                textStyle = TextStyle(
                    fontSize = 14.sp,
                    color = Color(0xFF222222)
                ),
                decorationBox = { innerTextField ->
                    Box {
                        if (emailOrPhone.isEmpty()) {
                            Text(
                                text = "Nhập email hoặc số điện thoại",
                                color = Color(0xFF9AA3AF),
                                fontSize = 14.sp
                            )
                        }

                        innerTextField()
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Nút gửi mã xác minh
        Button(
            onClick = onSendCode,
            modifier = Modifier
                .fillMaxWidth()
                .height(53.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForgotBlue
            )
        ) {
            Text(
                text = "Gửi mã xác minh",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Bạn đã nhớ mật khẩu?",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = "Đăng nhập ngay",
            modifier = Modifier.clickable {
                onBackToLogin()
            },
            color = ForgotBlue,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
