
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ResetBlue = Color(0xFF0879F9)

@Composable
fun ResetPasswordScreen(
    onResetPassword: () -> Unit = {},
    onBackToLogin: () -> Unit = {}
) {
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 25.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                modifier = Modifier.clickable {
                    onBackToLogin()
                },
                color = ResetBlue,
                fontSize = 35.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "Quay lại",
                modifier = Modifier.clickable {
                    onBackToLogin()
                },
                color = ResetBlue,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Box(
            modifier = Modifier
                .height(95.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text("🔐", fontSize = 65.sp)
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Đặt lại mật khẩu",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF171717),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Vui lòng tạo mật khẩu mới để bảo vệ tài khoản CashGo của bạn.",
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(38.dp))

        Text(
            text = "Mật khẩu mới",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF333333)
        )

        Spacer(modifier = Modifier.height(9.dp))

        PasswordInput(
            value = newPassword,
            onValueChange = {
                newPassword = it
                errorMessage = ""
            },
            hint = "Nhập mật khẩu mới"
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Xác nhận mật khẩu mới",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF333333)
        )

        Spacer(modifier = Modifier.height(9.dp))

        PasswordInput(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                errorMessage = ""
            },
            hint = "Nhập lại mật khẩu mới"
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = errorMessage,
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFE53935),
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                when {
                    newPassword.isBlank() || confirmPassword.isBlank() -> {
                        errorMessage = "Vui lòng nhập đầy đủ mật khẩu."
                    }

                    newPassword.length < 6 -> {
                        errorMessage = "Mật khẩu phải có ít nhất 6 ký tự."
                    }

                    newPassword != confirmPassword -> {
                        errorMessage = "Mật khẩu xác nhận không trùng khớp."
                    }

                    else -> {
                        errorMessage = ""
                        onResetPassword()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(53.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ResetBlue
            )
        ) {
            Text(
                text = "Cập nhật mật khẩu",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PasswordInput(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .background(Color(0xFFF7F9FC), RoundedCornerShape(11.dp))
            .border(1.dp, Color(0xFFE1E7EF), RoundedCornerShape(11.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            textStyle = TextStyle(
                fontSize = 14.sp,
                color = Color(0xFF222222)
            ),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = hint,
                            color = Color(0xFF9AA3AF),
                            fontSize = 14.sp
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}
