package com.example.cashgo1.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.FirebaseNetworkException

private val LoginBlue = Color(0xFF0879F9)

@Composable
fun LoginScreen(
    onLogin: () -> Unit = {},
    onRegister: () -> Unit = {},
    onForgotPassword: () -> Unit = {},
    onGoogleSignIn: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 25.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(35.dp))

        Box(
            modifier = Modifier
                .size(75.dp)
                .background(Color(0xFFEAF4FF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("🛍️", fontSize = 38.sp)
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "CashGo",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = LoginBlue
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Chào mừng trở lại!",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF171717)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Đăng nhập để tiếp tục nhận hoàn tiền",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Email",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF333333)
        )

        Spacer(modifier = Modifier.height(9.dp))

        InputField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
            },
            hint = "Nhập địa chỉ email",
            keyboardType = KeyboardType.Email,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(19.dp))

        Text(
            text = "Mật khẩu",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF333333)
        )

        Spacer(modifier = Modifier.height(9.dp))

        InputField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            hint = "Nhập mật khẩu",
            isPassword = true,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Quên mật khẩu?",
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isLoading) {
                    onForgotPassword()
                }
                .padding(end = 3.dp),
            color = LoginBlue,
            fontSize = 13.sp,
            textAlign = TextAlign.End
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = errorMessage,
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFE53935),
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(27.dp))

        // Đăng nhập bằng Firebase Authentication
        Button(
            onClick = {
                val cleanEmail = email.trim()

                when {
                    cleanEmail.isBlank() ||
                            password.isBlank() -> {
                        errorMessage =
                            "Vui lòng nhập đầy đủ email và mật khẩu."
                    }

                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(cleanEmail)
                        .matches() -> {
                        errorMessage =
                            "Địa chỉ email không hợp lệ."
                    }

                    else -> {
                        isLoading = true
                        errorMessage = ""

                        auth.signInWithEmailAndPassword(
                            cleanEmail,
                            password
                        ).addOnCompleteListener { task ->

                            isLoading = false

                            if (task.isSuccessful &&
                                task.result?.user != null
                            ) {
                                errorMessage = ""
                                password = ""

                                // Chỉ chuyển màn hình khi
                                // Firebase xác thực thành công
                                onLogin()

                            } else {
                                errorMessage = when (
                                    task.exception
                                ) {
                                    is FirebaseAuthInvalidUserException ->
                                        "Email hoặc mật khẩu không chính xác."

                                    is FirebaseAuthInvalidCredentialsException ->
                                        "Email hoặc mật khẩu không chính xác."

                                    is FirebaseNetworkException ->
                                        "Không có kết nối mạng. Vui lòng thử lại."

                                    else ->
                                        "Đăng nhập thất bại. Vui lòng thử lại."
                                }
                            }
                        }
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(53.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LoginBlue
            )
        ) {
            Text(
                text = if (isLoading)
                    "Đang đăng nhập..."
                else
                    "Đăng nhập",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Đăng nhập Google
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(53.dp)
                .background(
                    Color.White,
                    RoundedCornerShape(12.dp)
                )
                .border(
                    1.dp,
                    Color(0xFFE1E7EF),
                    RoundedCornerShape(12.dp)
                )
                .clickable(enabled = !isLoading) {
                    onGoogleSignIn()
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "G",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4285F4)
                )

                Spacer(modifier = Modifier.size(10.dp))

                Text(
                    text = "Tiếp tục với Google",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF333333)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Chưa có tài khoản? ",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Text(
                text = "Đăng ký",
                modifier = Modifier.clickable(
                    enabled = !isLoading
                ) {
                    onRegister()
                },
                color = LoginBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    enabled: Boolean = true
) {
    Row(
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
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword)
                    KeyboardType.Password
                else
                    keyboardType
            ),
            visualTransformation = if (isPassword)
                PasswordVisualTransformation()
            else
                VisualTransformation.None,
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
