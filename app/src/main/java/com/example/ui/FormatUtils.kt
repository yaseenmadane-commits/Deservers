package com.example.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import java.net.URI
import java.text.NumberFormat
import java.util.Locale

private val indianLocale = Locale.forLanguageTag("en-IN")

fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(indianLocale)
    return "₹${formatter.format(amount)}"
}

fun formatInrCompact(amount: Int): String {
    return when {
        amount >= 10000000 -> String.format(indianLocale, "₹%.2f Cr", amount / 10000000.0)
        amount >= 100000 -> String.format(indianLocale, "₹%.1fL", amount / 100000.0)
        else -> formatInr(amount)
    }
}

fun displayPortalHost(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    if (trimmed.isBlank()) return ""
    return try {
        val host = URI(trimmed).host.orEmpty()
        host.removePrefix("www.").ifBlank { trimmed.removePrefix("https://").removePrefix("http://") }
    } catch (_: Exception) {
        trimmed.removePrefix("https://").removePrefix("http://").removePrefix("www.").substringBefore("/")
    }
}

fun sanitizeHttpsUrl(rawUrl: String): String? {
    val trimmed = rawUrl.trim()
    if (trimmed.isBlank() || trimmed.any { it.isISOControl() || it.isWhitespace() }) {
        return null
    }
    val lower = trimmed.lowercase(Locale.US)
    val candidate = when {
        lower.startsWith("https://") -> trimmed
        lower.startsWith("http://") -> "https://" + trimmed.substring(7)
        "://" in lower || lower.startsWith("javascript:") || lower.startsWith("data:") ||
            lower.startsWith("file:") || lower.startsWith("content:") ||
            lower.startsWith("intent:") || lower.startsWith("vbscript:") ||
            lower.startsWith("tel:") || lower.startsWith("sms:") -> return null
        else -> "https://$trimmed"
    }
    return try {
        val uri = URI(candidate)
        val schemeOk = uri.scheme.equals("https", ignoreCase = true)
        val host = uri.host.orEmpty()
        if (!schemeOk || host.isBlank() || !host.contains('.')) {
            null
        } else {
            candidate
        }
    } catch (_: Exception) {
        null
    }
}

fun copyOfficialPortalUrl(context: Context, rawUrl: String) {
    val normalized = sanitizeHttpsUrl(rawUrl) ?: return
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Official Website Link", normalized))
    Toast.makeText(context, "Copied: $normalized", Toast.LENGTH_SHORT).show()
}

fun openOfficialPortalUrl(context: Context, rawUrl: String) {
    val normalized = sanitizeHttpsUrl(rawUrl)
    if (normalized == null) {
        Toast.makeText(context, "Invalid or unsafe link blocked.", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_VIEW, normalized.toUri()).apply {
        if (context !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        copyOfficialPortalUrl(context, normalized)
    } catch (_: Exception) {
        copyOfficialPortalUrl(context, normalized)
    }
}
