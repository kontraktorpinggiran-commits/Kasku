package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

enum class WalletType(val labelId: String) {
    CASH("Tunai"),
    BANK("Rekening Bank"),
    EWALLET("E-Wallet"),
    SAVINGS("Tabungan"),
    INVESTMENT("Investasi"),
    CREDIT("Kartu Kredit")
}

@JsonClass(generateAdapter = true)
@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: WalletType,
    val initialBalance: Long,
    val colorHex: Long,
    val iconKey: String,
    val note: String = "",
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
