package com.example.data.repository

import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.KasKuDatabase
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.WalletEntity
import com.example.data.local.WalletType
import com.example.data.model.FinancePresets
import com.example.data.model.TransactionItem
import com.example.data.model.WalletSummary
import com.example.data.sync.DriveSyncManager
import com.example.data.sync.SyncOutcome
import com.example.data.sync.SyncPreferencesState
import com.example.data.sync.SyncPreferencesStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.util.UUID

class FinanceRepository(
    private val database: KasKuDatabase,
    private val preferencesStore: SyncPreferencesStore,
    private val driveSyncManager: DriveSyncManager
) {
    private val walletDao = database.walletDao()
    private val transactionDao = database.transactionDao()

    val syncPreferencesFlow: Flow<SyncPreferencesState> = preferencesStore.preferencesFlow

    val walletSummariesFlow: Flow<List<WalletSummary>> = combine(
        walletDao.observeActiveWallets(),
        transactionDao.observeActiveTransactions()
    ) { wallets, transactions ->
        wallets.map { wallet ->
            var balance = wallet.initialBalance
            var totalIncome = 0L
            var totalExpense = 0L
            var count = 0

            for (tx in transactions) {
                when (tx.type) {
                    TransactionType.INCOME -> {
                        if (tx.walletId == wallet.id) {
                            balance += tx.amount
                            totalIncome += tx.amount
                            count++
                        }
                    }
                    TransactionType.EXPENSE -> {
                        if (tx.walletId == wallet.id) {
                            balance -= tx.amount
                            totalExpense += tx.amount
                            count++
                        }
                    }
                    TransactionType.TRANSFER -> {
                        if (tx.walletId == wallet.id) {
                            balance -= (tx.amount + tx.adminFee)
                            count++
                        }
                        if (tx.targetWalletId == wallet.id) {
                            balance += tx.amount
                            if (tx.walletId != wallet.id) count++
                        }
                    }
                }
            }

            WalletSummary(
                wallet = wallet,
                currentBalance = balance,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                transactionCount = count
            )
        }
    }

    val transactionItemsFlow: Flow<List<TransactionItem>> = combine(
        walletDao.observeActiveWallets(),
        transactionDao.observeActiveTransactions()
    ) { wallets, transactions ->
        val walletById = wallets.associateBy { it.id }
        transactions.mapNotNull { tx ->
            val source = walletById[tx.walletId] ?: return@mapNotNull null
            val target = tx.targetWalletId?.let { walletById[it] }
            if (tx.type == TransactionType.TRANSFER && target == null) {
                return@mapNotNull null
            }
            TransactionItem(
                transaction = tx,
                walletName = source.name,
                walletColorHex = source.colorHex,
                targetWalletName = target?.name,
                targetWalletColorHex = target?.colorHex
            )
        }
    }

    suspend fun createWallet(
        name: String,
        type: WalletType,
        initialBalance: Long,
        colorHex: Long,
        iconKey: String,
        note: String
    ): Result<WalletEntity> {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Nama dompet tidak boleh kosong."))
        }
        val now = System.currentTimeMillis()
        val entity = WalletEntity(
            id = UUID.randomUUID().toString(),
            name = cleanName.take(40),
            type = type,
            initialBalance = initialBalance,
            colorHex = colorHex,
            iconKey = iconKey,
            note = note.trim().take(120),
            isDeleted = false,
            createdAt = now,
            updatedAt = now
        )
        walletDao.upsertWallet(entity)
        return Result.success(entity)
    }

    suspend fun updateWallet(
        id: String,
        name: String,
        type: WalletType,
        initialBalance: Long,
        colorHex: Long,
        iconKey: String,
        note: String
    ): Result<WalletEntity> {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Nama dompet tidak boleh kosong."))
        }
        val existing = walletDao.getWalletById(id)
            ?: return Result.failure(IllegalArgumentException("Dompet tidak ditemukan."))
        val updated = existing.copy(
            name = cleanName.take(40),
            type = type,
            initialBalance = initialBalance,
            colorHex = colorHex,
            iconKey = iconKey,
            note = note.trim().take(120),
            updatedAt = System.currentTimeMillis()
        )
        walletDao.upsertWallet(updated)
        return Result.success(updated)
    }

    suspend fun countTransactionsForWallet(walletId: String): Int =
        transactionDao.countActiveTransactionsForWallet(walletId)

    suspend fun deleteWallet(walletId: String): Result<Unit> {
        val existing = walletDao.getWalletById(walletId)
            ?: return Result.failure(IllegalArgumentException("Dompet tidak ditemukan."))
        val now = System.currentTimeMillis()
        database.withTransaction {
            transactionDao.softDeleteTransactionsForWallet(existing.id, now)
            walletDao.softDeleteWallet(existing.id, now)
        }
        return Result.success(Unit)
    }

    suspend fun saveIncomeOrExpense(
        id: String?,
        type: TransactionType,
        amount: Long,
        walletId: String,
        category: String,
        title: String,
        note: String,
        timestamp: Long
    ): Result<TransactionEntity> {
        if (type == TransactionType.TRANSFER) {
            return Result.failure(IllegalArgumentException("Gunakan fungsi transfer untuk pindah dana antar dompet."))
        }
        if (amount <= 0L) {
            return Result.failure(IllegalArgumentException("Nominal transaksi harus lebih dari Rp0."))
        }
        val wallet = walletDao.getWalletById(walletId)
        if (wallet == null || wallet.isDeleted) {
            return Result.failure(IllegalArgumentException("Pilih dompet yang valid."))
        }
        val cleanCategory = category.trim().ifEmpty { "Lainnya" }
        val cleanTitle = title.trim().ifEmpty { cleanCategory }.take(60)
        val now = System.currentTimeMillis()
        val entity = TransactionEntity(
            id = id ?: UUID.randomUUID().toString(),
            type = type,
            amount = amount,
            adminFee = 0L,
            walletId = walletId,
            targetWalletId = null,
            category = cleanCategory,
            title = cleanTitle,
            note = note.trim().take(160),
            timestamp = timestamp,
            isDeleted = false,
            updatedAt = now
        )
        transactionDao.upsertTransaction(entity)
        return Result.success(entity)
    }

    suspend fun saveTransfer(
        id: String?,
        sourceWalletId: String,
        targetWalletId: String,
        amount: Long,
        adminFee: Long,
        title: String,
        note: String,
        timestamp: Long
    ): Result<TransactionEntity> {
        if (sourceWalletId == targetWalletId) {
            return Result.failure(IllegalArgumentException("Dompet asal dan dompet tujuan tidak boleh sama."))
        }
        if (amount <= 0L) {
            return Result.failure(IllegalArgumentException("Nominal transfer harus lebih dari Rp0."))
        }
        if (adminFee < 0L) {
            return Result.failure(IllegalArgumentException("Biaya admin tidak boleh bernilai negatif."))
        }
        val source = walletDao.getWalletById(sourceWalletId)
        val target = walletDao.getWalletById(targetWalletId)
        if (source == null || source.isDeleted || target == null || target.isDeleted) {
            return Result.failure(IllegalArgumentException("Dompet asal atau tujuan tidak valid."))
        }
        val cleanTitle = title.trim().ifEmpty { "Transfer ${source.name} → ${target.name}" }.take(60)
        val now = System.currentTimeMillis()
        val entity = TransactionEntity(
            id = id ?: UUID.randomUUID().toString(),
            type = TransactionType.TRANSFER,
            amount = amount,
            adminFee = adminFee,
            walletId = sourceWalletId,
            targetWalletId = targetWalletId,
            category = FinancePresets.TRANSFER_CATEGORY,
            title = cleanTitle,
            note = note.trim().take(160),
            timestamp = timestamp,
            isDeleted = false,
            updatedAt = now
        )
        transactionDao.upsertTransaction(entity)
        return Result.success(entity)
    }

    suspend fun deleteTransaction(transactionId: String) {
        transactionDao.softDeleteTransaction(transactionId, System.currentTimeMillis())
    }

    suspend fun linkDriveFileAndSync(uri: Uri): SyncOutcome {
        val displayName = driveSyncManager.resolveDisplayName(uri)
        preferencesStore.saveLinkedFile(uri.toString(), displayName)
        return driveSyncManager.syncTwoWay(uri)
    }

    suspend fun syncNow(): SyncOutcome {
        val prefs = preferencesStore.preferencesFlow.first()
        val uriString = prefs.linkedFileUri
            ?: return SyncOutcome.Error("Belum ada file Google Drive yang terhubung.")
        return driveSyncManager.syncTwoWay(Uri.parse(uriString))
    }

    suspend fun triggerAutoSyncIfEnabled(): SyncOutcome? {
        val prefs = preferencesStore.preferencesFlow.first()
        val uriString = prefs.linkedFileUri
        if (!prefs.autoSyncEnabled || uriString.isNullOrBlank()) return null
        return driveSyncManager.syncTwoWay(Uri.parse(uriString))
    }

    suspend fun unlinkDriveFile() {
        preferencesStore.clearLinkedFile()
    }

    suspend fun setAutoSyncEnabled(enabled: Boolean) {
        preferencesStore.setAutoSyncEnabled(enabled)
    }

    suspend fun setHideBalances(hidden: Boolean) {
        preferencesStore.setHideBalances(hidden)
    }
}
