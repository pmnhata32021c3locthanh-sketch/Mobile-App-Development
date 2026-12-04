package com.example.cashgo1.data

import java.net.URI
import java.net.URLEncoder

object AffiliateService {

    fun detectPlatform(url: String): String {
        val uri = runCatching {
            URI(url.trim())
        }.getOrNull() ?: return "INVALID"

        if (!uri.scheme.equals("https", ignoreCase = true)) {
            return "INVALID"
        }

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
        val encodedUrl = URLEncoder.encode(
            url.trim(),
            "UTF-8"
        )

        return when (detectPlatform(url)) {

            "Shopee" ->
                "https://example.com/aff/shopee-demo?url=$encodedUrl"

            "TikTok" ->
                "https://example.com/aff/tiktok-demo?url=$encodedUrl"

            else ->
                "Link không hợp lệ"
        }
    }

    fun isValidLink(url: String): Boolean {
        return detectPlatform(url) != "INVALID"
    }
}