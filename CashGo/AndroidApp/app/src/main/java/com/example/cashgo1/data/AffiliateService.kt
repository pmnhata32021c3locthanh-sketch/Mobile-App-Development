package com.example.cashgo1.data
import java.net.URI

object AffiliateService {

    fun detectPlatform(url: String): String {
        val uri = runCatching {
            URI(url.trim())
        }.getOrNull() ?: return "INVALID"

        if (uri.scheme != "https") return "INVALID"

        val host = uri.host?.lowercase()
            ?: return "INVALID"

        return when {
            host == "shopee.vn" ||
                    host.endsWith(".shopee.vn") -> "Shopee"

            host == "tiktok.com" ||
                    host.endsWith(".tiktok.com") -> "TikTok"

            else -> "INVALID"
        }
    }

    fun convertLink(url: String): String {
        return when (detectPlatform(url)) {
            "Shopee" ->
                "https://example.com/aff/shopee-demo"

            "TikTok" ->
                "https://example.com/aff/tiktok-demo"

            else ->
                "Link không hợp lệ"
        }
    }
}

