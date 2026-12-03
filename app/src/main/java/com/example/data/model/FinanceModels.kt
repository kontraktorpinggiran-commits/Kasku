package com.example.data.model

import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.WalletEntity

data class WalletSummary(
    val wallet: WalletEntity,
    val currentBalance: Long,
    val totalIncome: Long,
    val totalExpense: Long,
    val transactionCount: Int
)

data class TransactionItem(
    val transaction: TransactionEntity,
    val walletName: String,
    val walletColorHex: Long,
    val targetWalletName: String? = null,
    val targetWalletColorHex: Long? = null
)

data class CategoryPreset(
    val name: String,
    val iconKey: String,
    val colorHex: Long,
    val type: TransactionType
)

object FinancePresets {
    val incomeCategories: List<CategoryPreset> = listOf(
        CategoryPreset("Gaji", "work", 0xFF0E8A5F, TransactionType.INCOME),
        CategoryPreset("Bisnis", "store", 0xFF1A7A7A, TransactionType.INCOME),
        CategoryPreset("Bonus", "stars", 0xFFD08726, TransactionType.INCOME),
        CategoryPreset("Investasi", "trending_up", 0xFF2B62B8, TransactionType.INCOME),
        CategoryPreset("Hadiah", "gift", 0xFF8B4CA8, TransactionType.INCOME),
        CategoryPreset("Lainnya", "more", 0xFF566B64, TransactionType.INCOME)
    )

    val expenseCategories: List<CategoryPreset> = listOf(
        CategoryPreset("Makanan & Minuman", "restaurant", 0xFFD45B3E, TransactionType.EXPENSE),
        CategoryPreset("Transportasi", "commute", 0xFF2B62B8, TransactionType.EXPENSE),
        CategoryPreset("Belanja", "shopping_bag", 0xFFC93B6B, TransactionType.EXPENSE),
        CategoryPreset("Tagihan & Utilitas", "receipt", 0xFFB8791E, TransactionType.EXPENSE),
        CategoryPreset("Rumah Tangga", "home", 0xFF1F7A6B, TransactionType.EXPENSE),
        CategoryPreset("Kesehatan", "medical", 0xFFC93B4B, TransactionType.EXPENSE),
        CategoryPreset("Hiburan", "movie", 0xFF7B4CA8, TransactionType.EXPENSE),
        CategoryPreset("Pendidikan", "school", 0xFF2E7D8B, TransactionType.EXPENSE),
        CategoryPreset("Lainnya", "more", 0xFF566B64, TransactionType.EXPENSE)
    )

    const val TRANSFER_CATEGORY = "Transfer Antar Dompet"

    val walletColors: List<Long> = listOf(
        0xFF0B5D4B, // Deep Emerald
        0xFF1D4E89, // Classic Cobalt
        0xFFC86D2D, // Warm Terracotta
        0xFF6B3F7B, // Plum Slate
        0xFF1C7C7D, // Sea Teal
        0xFFA83A4B, // Burgundy Coral
        0xFF2C3E50, // Charcoal Navy
        0xFF8F6B28  // Antique Gold
    )

    val walletIcons: List<Pair<String, String>> = listOf(
        "wallet" to "Dompet",
        "bank" to "Bank",
        "ewallet" to "E-Wallet",
        "savings" to "Tabungan",
        "investment" to "Investasi",
        "credit" to "Kartu"
    )
}
