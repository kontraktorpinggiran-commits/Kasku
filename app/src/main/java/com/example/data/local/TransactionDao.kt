package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE isDeleted = 0 ORDER BY timestamp DESC, updatedAt DESC")
    fun observeActiveTransactions(): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE isDeleted = 0 AND (walletId = :walletId OR targetWalletId = :walletId)
        ORDER BY timestamp DESC, updatedAt DESC
        """
    )
    fun observeTransactionsForWallet(walletId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactionsIncludingDeleted(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getTransactionById(id: String): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransactions(transactions: List<TransactionEntity>)

    @Query("UPDATE transactions SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDeleteTransaction(id: String, updatedAt: Long)

    @Query(
        """
        UPDATE transactions
        SET isDeleted = 1, updatedAt = :updatedAt
        WHERE isDeleted = 0 AND (walletId = :walletId OR targetWalletId = :walletId)
        """
    )
    suspend fun softDeleteTransactionsForWallet(walletId: String, updatedAt: Long)

    @Query(
        """
        SELECT COUNT(*) FROM transactions
        WHERE isDeleted = 0 AND (walletId = :walletId OR targetWalletId = :walletId)
        """
    )
    suspend fun countActiveTransactionsForWallet(walletId: String): Int
}
