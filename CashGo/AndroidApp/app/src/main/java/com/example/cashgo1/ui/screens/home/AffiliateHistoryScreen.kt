
package com.example.cashgo1.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cashgo1.data.FirebaseRepository
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.CancellationException
import java.text.SimpleDateFormat
import java.util.Locale

private val HistoryBlue = Color(0xFF0879F9)

@Composable
fun AffiliateHistoryScreen(
    onBackClick: () -> Unit = {}
) {
    var links by remember {
        mutableStateOf<List<DocumentSnapshot>>(emptyList())
    }

    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf("Tất cả") }
    var copiedId by remember { mutableStateOf("") }
    var refreshKey by remember { mutableStateOf(0) }

    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(refreshKey) {
        loading = true
        errorMessage = ""

        try {
            links = FirebaseRepository.getAffiliateLinks()

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            errorMessage = e.message
                ?: "Không tải được lịch sử"

        } finally {
            loading = false
        }
    }

    val filteredLinks = links.filter {
        selectedPlatform == "Tất cả" ||
                it.getString("platform") == selectedPlatform
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackClick) {
                Text(
                    text = "←",
                    fontSize = 26.sp,
                    color = HistoryBlue
                )
            }

            Text(
                text = "Lịch sử chuyển đổi link",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    HistoryBlue,
                    RoundedCornerShape(16.dp)
                )
                .padding(20.dp)
        ) {
            Text(
                text = "Tổng số link đã chuyển đổi",
                color = Color.White,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (loading || errorMessage.isNotEmpty()) {
                    "—"
                } else {
                    links.size.toString()
                },
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            listOf("Tất cả", "Shopee", "TikTok").forEach { platform ->

                Button(
                    onClick = {
                        selectedPlatform = platform
                    },

                    modifier = Modifier.weight(1f),

                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            if (selectedPlatform == platform) {
                                HistoryBlue
                            } else {
                                Color(0xFFF0F4F8)
                            },

                        contentColor =
                            if (selectedPlatform == platform) {
                                Color.White
                            } else {
                                Color.DarkGray
                            }
                    ),

                    contentPadding = PaddingValues(8.dp),

                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = platform,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {

            loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = HistoryBlue
                    )
                }
            }

            errorMessage.isNotEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorMessage,
                        color = Color.Red
                    )

                    TextButton(
                        onClick = { refreshKey++ }
                    ) {
                        Text("Thử lại")
                    }
                }
            }

            filteredLinks.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Chưa có lịch sử chuyển đổi",
                        color = Color.Gray
                    )
                }
            }

            else -> {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = filteredLinks,
                        key = { it.id }
                    ) { document ->

                        val platform =
                            document.getString("platform")
                                .orEmpty()

                        val originalLink =
                            document.getString("originalLink")
                                .orEmpty()

                        val affiliateLink =
                            document.getString("affiliateLink")
                                .orEmpty()

                        val createdAt =
                            document.getTimestamp("createdAt")
                                ?.toDate()

                        val time = createdAt?.let {
                            SimpleDateFormat(
                                "dd/MM/yyyy - HH:mm",
                                Locale.getDefault()
                            ).format(it)
                        } ?: "Chưa xác định"

                        val platformColor =
                            if (platform == "Shopee") {
                                Color(0xFFEE4D2D)
                            } else {
                                Color.Black
                            }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Color(0xFFF5F7FA),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(16.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween,
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = if (platform == "Shopee") {
                                        "🛍️ Shopee"
                                    } else {
                                        "🎵 TikTok Shop"
                                    },
                                    color = platformColor,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "✓ Thành công",
                                    color = Color(0xFF16A05D),
                                    fontSize = 12.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = time,
                                color = Color.Gray,
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            HorizontalDivider()

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Link sản phẩm gốc",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = originalLink,
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Link Affiliate demo",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = affiliateLink,
                                color = HistoryBlue,
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {

                                    clipboardManager.setText(
                                        AnnotatedString(
                                            affiliateLink
                                        )
                                    )

                                    copiedId = document.id
                                },

                                modifier = Modifier.fillMaxWidth(),

                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HistoryBlue
                                ),

                                shape = RoundedCornerShape(8.dp)
                            ) {

                                Text(
                                    text = if (
                                        copiedId == document.id
                                    ) {
                                        "✓ Đã sao chép"
                                    } else {
                                        "Sao chép link AFF"
                                    }
                                )
                            }

                            Text(
                                text = "Link demo, chưa phát sinh hoa hồng.",
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
