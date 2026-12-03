
package com.example.cashgo1.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val WithdrawBlue = Color(0xFF246BFD)
private val WithdrawDark = Color(0xFF172B4D)
private val WithdrawGray = Color(0xFF8993A4)
private val WithdrawBackground = Color(0xFFF5F7FB)

@Composable
fun WithdrawScreen() {
    var amount by remember { mutableStateOf("") }
    var selectedBank by remember { mutableStateOf("Vietcombank") }
    var accountName by remember { mutableStateOf("NGUYEN VAN A") }
    var accountNumber by remember { mutableStateOf("0123456789") }
    var showBanks by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val banks = listOf(
        "Vietcombank",
        "MB Bank",
        "Techcombank",
        "BIDV",
        "VietinBank",
        "ACB"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WithdrawBackground)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                fontSize = 32.sp,
                color = WithdrawDark,
                modifier = Modifier.clickable { }
            )

            Text(
                text = "Rút tiền",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = WithdrawDark,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            )

            Text(
                text = "Lịch sử",
                fontSize = 13.sp,
                color = WithdrawBlue,
                modifier = Modifier.clickable { }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            // Balance card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        WithdrawBlue,
                        RoundedCornerShape(18.dp)
                    )
                    .padding(20.dp)
            ) {
                Text(
                    text = "SỐ DƯ CÓ THỂ RÚT",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "1.250.000 đ",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Số tiền khả dụng trong ví CashGo",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Số tiền muốn rút",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = WithdrawDark
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(
                        1.dp,
                        Color(0xFFE2E7F0),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = amount,
                    onValueChange = {
                        if (it.all { char -> char.isDigit() }) {
                            amount = it
                            message = ""
                        }
                    },
                    modifier = Modifier.weight(1f),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 20.sp,
                        color = WithdrawDark,
                        fontWeight = FontWeight.Bold
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    decorationBox = { innerTextField ->
                        if (amount.isEmpty()) {
                            Text(
                                "Nhập số tiền",
                                color = WithdrawGray,
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    }
                )

                Text(
                    text = "VNĐ",
                    color = WithdrawGray,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("50000", "100000", "200000").forEach { value ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                Color.White,
                                RoundedCornerShape(10.dp)
                            )
                            .border(
                                1.dp,
                                Color(0xFFE2E7F0),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                amount = value
                                message = ""
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (value) {
                                "50000" -> "50.000"
                                "100000" -> "100.000"
                                else -> "200.000"
                            },
                            fontSize = 12.sp,
                            color = WithdrawBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Thông tin nhận tiền",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = WithdrawDark
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Bank selection
            Column {
                Text(
                    text = "Ngân hàng",
                    fontSize = 13.sp,
                    color = WithdrawGray
                )

                Spacer(modifier = Modifier.height(7.dp))

                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .border(
                                1.dp,
                                Color(0xFFE2E7F0),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                showBanks = !showBanks
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedBank,
                            color = WithdrawDark,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )

                        Text("⌄", color = WithdrawGray, fontSize = 20.sp)
                    }

                    DropdownMenu(
                        expanded = showBanks,
                        onDismissRequest = { showBanks = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        banks.forEach { bank ->
                            DropdownMenuItem(
                                text = { Text(bank) },
                                onClick = {
                                    selectedBank = bank
                                    showBanks = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Tên chủ tài khoản",
                fontSize = 13.sp,
                color = WithdrawGray
            )

            Spacer(modifier = Modifier.height(7.dp))

            OutlinedTextField(
                value = accountName,
                onValueChange = { accountName = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WithdrawBlue,
                    unfocusedBorderColor = Color(0xFFE2E7F0)
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Số tài khoản",
                fontSize = 13.sp,
                color = WithdrawGray
            )

            Spacer(modifier = Modifier.height(7.dp))

            OutlinedTextField(
                value = accountNumber,
                onValueChange = { accountNumber = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WithdrawBlue,
                    unfocusedBorderColor = Color(0xFFE2E7F0)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Thời gian xử lý dự kiến: 1–3 ngày làm việc.",
                fontSize = 12.sp,
                color = WithdrawGray
            )

            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    color = Color(0xFFE05252),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val value = amount.toLongOrNull()
                    message = when {
                        value == null || value <= 0 ->
                            "Vui lòng nhập số tiền hợp lệ."
                        value > 1250000 ->
                            "Số tiền vượt quá số dư có thể rút."
                        accountName.isBlank() ->
                            "Vui lòng nhập tên chủ tài khoản."
                        accountNumber.isBlank() ->
                            "Vui lòng nhập số tài khoản."
                        else ->
                            "Yêu cầu rút tiền đã được ghi nhận (bản demo)."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WithdrawBlue
                )
            ) {
                Text(
                    text = "Xác nhận rút tiền",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
