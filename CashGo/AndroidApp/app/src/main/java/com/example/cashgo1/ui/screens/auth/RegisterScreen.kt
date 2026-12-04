
package com.example.cashgo1.ui.screens.auth
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RegisterBlue = Color(0xFF0879F9)

@Composable
fun RegisterScreen(
    onRegister: () -> Unit = {},
    onLogin: () -> Unit = {}
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 25.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Tạo tài khoản",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF171717)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tham gia CashGo để nhận nhiều ưu đãi",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(27.dp))

        RegisterLabel("Họ và tên")
        RegisterInput(
            value = fullName,
            onValueChange = {
                fullName = it
                errorMessage = ""
            },
            hint = "Nhập họ và tên"
        )

        Spacer(modifier = Modifier.height(14.dp))

        RegisterLabel("Email")
        RegisterInput(
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
            },
            hint = "Nhập địa chỉ email"
        )

        Spacer(modifier = Modifier.height(14.dp))

        RegisterLabel("Số điện thoại")
        RegisterInput(
            value = phone,
            onValueChange = {
                phone = it
                errorMessage = ""
            },
            hint = "Nhập số điện thoại",
            keyboardType = KeyboardType.Phone
        )

        Spacer(modifier = Modifier.height(14.dp))

        RegisterLabel("Mật khẩu")
        RegisterInput(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            hint = "Tạo mật khẩu",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        RegisterLabel("Xác nhận mật khẩu")
        RegisterInput(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                errorMessage = ""
            },
            hint = "Nhập lại mật khẩu",
            isPassword = true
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

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                when {
                    fullName.isBlank() ||
                            email.isBlank() ||
                            phone.isBlank() ||
                            password.isBlank() ||
                            confirmPassword.isBlank() -> {
                        errorMessage = "Vui lòng nhập đầy đủ thông tin."
                    }

                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.trim())
                        .matches() -> {
                        errorMessage = "Địa chỉ email không hợp lệ."
                    }

                    !phone.matches(Regex("^0[0-9]{9}$")) -> {
                        errorMessage = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0."
                    }

                    password.length < 6 -> {
                        errorMessage = "Mật khẩu phải có ít nhất 6 ký tự."
                    }

                    password != confirmPassword -> {
                        errorMessage = "Mật khẩu xác nhận không trùng khớp."
                    }

                    else -> {
                        errorMessage = ""
                        onRegister()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(53.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RegisterBlue
            )
        ) {
            Text(
                "Đăng ký",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Đã có tài khoản? ",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Text(
                "Đăng nhập",
                modifier = Modifier.clickable {
                    onLogin()
                },
                color = RegisterBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RegisterLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFF333333)
    )

    Spacer(modifier = Modifier.height(7.dp))
}


@Composable
private fun RegisterInput(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(
                Color(0xFFF7F9FC),
                RoundedCornerShape(11.dp)
            )
            .border(
                1.dp,
                Color(0xFFE1E7EF),
                RoundedCornerShape(11.dp)
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) {
                    KeyboardType.Password
                } else {
                    keyboardType
                }
            ),
            visualTransformation = if (isPassword) {
                PasswordVisualTransformation()
            } else {
                androidx.compose.ui.text.input.VisualTransformation.None
            },
            textStyle = TextStyle(
                fontSize = 14.sp,
                color = Color(0xFF222222)
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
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
