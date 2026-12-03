package com.example.data.sync

import com.example.data.local.TransactionEntity
import com.example.data.local.WalletEntity
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DriveSyncPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAt: Long,
    val deviceLabel: String,
    val wallets: List<WalletEntity>,
    val transactions: List<TransactionEntity>
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

data class SyncPreferencesState(
    val linkedFileUri: String? = null,
    val linkedFileName: String? = null,
    val lastSyncedAt: Long? = null,
    val autoSyncEnabled: Boolean = true,
    val hideBalances: Boolean = false
)

sealed interface SyncOutcome {
    data object Idle : SyncOutcome
    data object Syncing : SyncOutcome
    data class Success(
        val message: String,
        val activeWalletsCount: Int,
        val activeTransactionsCount: Int,
        val syncedAt: Long
    ) : SyncOutcome

    data class Error(val message: String) : SyncOutcome
}
