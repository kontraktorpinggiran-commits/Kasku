package com.example.ui.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.local.TransactionType
import com.example.data.model.FinancePresets
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val indonesiaLocale = Locale("in", "ID")

    fun formatRupiah(amount: Long, showPlusSign: Boolean = false, masked: Boolean = false): String {
        if (masked) return "Rp ••••••"
        val formatter = NumberFormat.getNumberInstance(indonesiaLocale)
        val formattedAbs = formatter.format(abs(amount))
        return when {
            amount < 0 -> "-Rp$formattedAbs"
            showPlusSign && amount > 0 -> "+Rp$formattedAbs"
            else -> "Rp$formattedAbs"
        }
    }

    fun formatRupiahCompact(amount: Long, masked: Boolean = false): String {
        if (masked) return "Rp •••"
        val absVal = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absVal >= 1_000_000_000L -> String.format(indonesiaLocale, "%sRp%.1fM", sign, absVal / 1_000_000_000.0)
            absVal >= 1_000_000L -> String.format(indonesiaLocale, "%sRp%.1fJt", sign, absVal / 1_000_000.0)
            absVal >= 10_000L -> String.format(indonesiaLocale, "%sRp%.0frb", sign, absVal / 1_000.0)
            else -> formatRupiah(amount)
        }
    }

    fun formatDateHeader(timestamp: Long): String {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = timestamp }
        val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
        val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)

        if (sameYear && dayDiff == 0) return "Hari Ini"
        if (sameYear && dayDiff == 1) return "Kemarin"
        val pattern = if (sameYear) "EEEE, dd MMM" else "dd MMM yyyy"
        return SimpleDateFormat(pattern, indonesiaLocale).format(Date(timestamp))
    }

    fun formatShortDateTime(timestamp: Long): String {
        return SimpleDateFormat("dd MMM yyyy, HH:mm", indonesiaLocale).format(Date(timestamp))
    }

    fun formatDateOnly(timestamp: Long): String {
        return SimpleDateFormat("dd MMM yyyy", indonesiaLocale).format(Date(timestamp))
    }

    fun formatMonthYear(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", indonesiaLocale).format(cal.time)
    }

    fun parseRupiahInput(raw: String): Long {
        val digitsOnly = raw.filter { it.isDigit() }
        return digitsOnly.toLongOrNull() ?: 0L
    }

    fun walletIcon(iconKey: String): ImageVector = when (iconKey) {
        "bank" -> Icons.Rounded.AccountBalance
        "ewallet" -> Icons.Rounded.PhoneAndroid
        "savings" -> Icons.Rounded.Savings
        "investment" -> Icons.AutoMirrored.Rounded.TrendingUp
        "credit" -> Icons.Rounded.CreditCard
        else -> Icons.Rounded.AccountBalanceWallet
    }

    fun categoryIcon(category: String, type: TransactionType): ImageVector {
        if (type == TransactionType.TRANSFER) return Icons.Rounded.SwapHoriz
        val key = (FinancePresets.incomeCategories + FinancePresets.expenseCategories)
            .firstOrNull { it.name.equals(category, ignoreCase = true) }
            ?.iconKey
        return when (key) {
            "work" -> Icons.Rounded.Work
            "store" -> Icons.Rounded.Storefront
            "stars" -> Icons.Rounded.Star
            "trending_up" -> Icons.AutoMirrored.Rounded.TrendingUp
            "gift" -> Icons.Rounded.CardGiftcard
            "restaurant" -> Icons.Rounded.Restaurant
            "commute" -> Icons.Rounded.DirectionsBus
            "shopping_bag" -> Icons.Rounded.ShoppingBag
            "receipt" -> Icons.Rounded.ReceiptLong
            "home" -> Icons.Rounded.Home
            "medical" -> Icons.Rounded.LocalHospital
            "movie" -> Icons.Rounded.Movie
            "school" -> Icons.Rounded.School
            else -> Icons.Rounded.Category
        }
    }
}
