package com.example.data.sync

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.room.withTransaction
import com.example.data.local.KasKuDatabase
import com.example.data.local.TransactionEntity
import com.example.data.local.WalletEntity
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class DriveSyncManager(
    private val context: Context,
    private val database: KasKuDatabase,
    private val preferencesStore: SyncPreferencesStore
) {
    private val moshi: Moshi = Moshi.Builder().build()
    private val payloadAdapter = moshi.adapter(DriveSyncPayload::class.java).indent("  ")

    fun resolveDisplayName(uri: Uri): String {
        val resolver = context.contentResolver
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIdx >= 0 && cursor.moveToFirst()) {
                val displayName = cursor.getString(nameIdx)
                if (!displayName.isNullOrBlank()) return displayName
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "KasKu_Sync.json"
    }

    suspend fun syncTwoWay(uri: Uri): SyncOutcome = withContext(Dispatchers.IO) {
        try {
            val remotePayload = readPayloadFromUri(uri)
            val localWallets = database.walletDao().getAllWalletsIncludingDeleted()
            val localTransactions = database.transactionDao().getAllTransactionsIncludingDeleted()

            val mergedWallets = mergeWallets(
                local = localWallets,
                remote = remotePayload?.wallets.orEmpty()
            )
            val validWalletIds = mergedWallets.map { it.id }.toSet()

            val mergedTransactions = mergeTransactions(
                local = localTransactions,
                remote = remotePayload?.transactions.orEmpty(),
                validWalletIds = validWalletIds
            )

            database.withTransaction {
                if (mergedWallets.isNotEmpty()) {
                    database.walletDao().upsertWallets(mergedWallets)
                }
                if (mergedTransactions.isNotEmpty()) {
                    database.transactionDao().upsertTransactions(mergedTransactions)
                }
            }

            val now = System.currentTimeMillis()
            val updatedPayload = DriveSyncPayload(
                schemaVersion = DriveSyncPayload.CURRENT_SCHEMA_VERSION,
                exportedAt = now,
                deviceLabel = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
                wallets = mergedWallets,
                transactions = mergedTransactions
            )

            writePayloadToUri(uri, updatedPayload)
            preferencesStore.updateLastSyncedAt(now)

            val activeWallets = mergedWallets.count { !it.isDeleted }
            val activeTransactions = mergedTransactions.count { !it.isDeleted }

            SyncOutcome.Success(
                message = "Sinkronisasi selesai: $activeWallets dompet & $activeTransactions transaksi tersimpan di Drive.",
                activeWalletsCount = activeWallets,
                activeTransactionsCount = activeTransactions,
                syncedAt = now
            )
        } catch (e: SecurityException) {
            SyncOutcome.Error("Izin akses file Drive kedaluwarsa. Silakan hubungkan ulang file sinkronisasi.")
        } catch (e: IOException) {
            SyncOutcome.Error("Gagal membaca atau menulis file Drive. Periksa koneksi internet Anda.")
        } catch (e: Exception) {
            SyncOutcome.Error("Format file sinkronisasi tidak valid atau rusak.")
        }
    }

    private fun readPayloadFromUri(uri: Uri): DriveSyncPayload? {
        val content = context.contentResolver.openInputStream(uri)?.use { stream ->
            val bytes = stream.readBytes()
            if (bytes.size > MAX_PAYLOAD_BYTES) {
                throw IllegalArgumentException("Ukuran file sinkronisasi melebihi batas aman.")
            }
            bytes.toString(Charsets.UTF_8)
        } ?: return null

        val trimmed = content.trim()
        if (trimmed.isEmpty()) return null

        val parsed = payloadAdapter.fromJson(trimmed)
            ?: throw IllegalArgumentException("Konten JSON kosong atau tidak valid.")

        if (parsed.schemaVersion > DriveSyncPayload.CURRENT_SCHEMA_VERSION) {
            throw IllegalArgumentException("Versi skema file Drive lebih baru dari aplikasi ini.")
        }
        return parsed
    }

    private fun writePayloadToUri(uri: Uri, payload: DriveSyncPayload) {
        val json = payloadAdapter.toJson(payload)
        val outputStream = context.contentResolver.openOutputStream(uri, "wt")
            ?: context.contentResolver.openOutputStream(uri, "w")
            ?: throw IOException("Tidak dapat membuka aliran tulis ke file Drive.")
        outputStream.use { stream ->
            stream.write(json.toByteArray(Charsets.UTF_8))
            stream.flush()
        }
    }

    internal fun mergeWallets(
        local: List<WalletEntity>,
        remote: List<WalletEntity>
    ): List<WalletEntity> {
        val merged = LinkedHashMap<String, WalletEntity>()
        for (wallet in local) {
            merged[wallet.id] = wallet
        }
        for (wallet in remote) {
            val existing = merged[wallet.id]
            if (existing == null || wallet.updatedAt > existing.updatedAt) {
                merged[wallet.id] = wallet
            }
        }
        return merged.values.sortedBy { it.createdAt }
    }

    internal fun mergeTransactions(
        local: List<TransactionEntity>,
        remote: List<TransactionEntity>,
        validWalletIds: Set<String>
    ): List<TransactionEntity> {
        val merged = LinkedHashMap<String, TransactionEntity>()
        for (tx in local) {
            merged[tx.id] = tx
        }
        for (tx in remote) {
            val hasValidSource = tx.walletId in validWalletIds
            val hasValidTarget = tx.targetWalletId == null || tx.targetWalletId in validWalletIds
            if (!hasValidSource || !hasValidTarget) continue

            val existing = merged[tx.id]
            if (existing == null || tx.updatedAt > existing.updatedAt) {
                merged[tx.id] = tx
            }
        }
        return merged.values.sortedByDescending { it.timestamp }
    }

    companion object {
        private const val MAX_PAYLOAD_BYTES = 10 * 1024 * 1024 // 10 MB safety limit
    }
}
