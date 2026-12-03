package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.KasKuDatabase
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.WalletEntity
import com.example.data.local.WalletType
import com.example.data.model.TransactionItem
import com.example.data.model.WalletSummary
import com.example.data.repository.FinanceRepository
import com.example.data.sync.DriveSyncManager
import com.example.data.sync.SyncOutcome
import com.example.data.sync.SyncPreferencesState
import com.example.data.sync.SyncPreferencesStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class KasKuTab(val label: String) {
    DASHBOARD("Beranda"),
    WALLETS("Dompet"),
    HISTORY("Riwayat"),
    SYNC("Drive Sync")
}

data class CategorySpend(
    val category: String,
    val total: Long,
    val share: Float
)

data class KasKuUiState(
    val selectedTab: KasKuTab = KasKuTab.DASHBOARD,
    val wallets: List<WalletSummary> = emptyList(),
    val allTransactions: List<TransactionItem> = emptyList(),
    val filteredTransactions: List<TransactionItem> = emptyList(),
    val totalBalance: Long = 0L,
    val monthlyIncome: Long = 0L,
    val monthlyExpense: Long = 0L,
    val monthlyTransferVolume: Long = 0L,
    val expenseBreakdown: List<CategorySpend> = emptyList(),
    val selectedMonthYear: Pair<Int, Int> = currentYearMonth(),
    val searchQuery: String = "",
    val filterType: TransactionType? = null,
    val filterWalletId: String? = null,
    val syncPrefs: SyncPreferencesState = SyncPreferencesState(),
    val syncOutcome: SyncOutcome = SyncOutcome.Idle
) {
    companion object {
        fun currentYearMonth(): Pair<Int, Int> {
            val cal = Calendar.getInstance()
            return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
        }
    }
}

sealed interface ActiveSheet {
    data class WalletEditor(val wallet: WalletEntity? = null) : ActiveSheet
    data class TransactionEditor(
        val initialType: TransactionType = TransactionType.EXPENSE,
        val editing: TransactionEntity? = null,
        val preselectedWalletId: String? = null
    ) : ActiveSheet
    data class TransferEditor(
        val editing: TransactionEntity? = null,
        val preselectedSourceWalletId: String? = null
    ) : ActiveSheet
    data class DeleteWalletConfirm(
        val wallet: WalletSummary,
        val affectedTransactionsCount: Int
    ) : ActiveSheet
}

private data class FilterState(
    val selectedTab: KasKuTab = KasKuTab.DASHBOARD,
    val selectedMonthYear: Pair<Int, Int> = KasKuUiState.currentYearMonth(),
    val searchQuery: String = "",
    val filterType: TransactionType? = null,
    val filterWalletId: String? = null
)

class KasKuViewModel(application: Application) : AndroidViewModel(application) {
    private val database = KasKuDatabase.getInstance(application)
    private val prefsStore = SyncPreferencesStore(application)
    private val syncManager = DriveSyncManager(application, database, prefsStore)
    private val repository = FinanceRepository(database, prefsStore, syncManager)

    private val filterState = MutableStateFlow(FilterState())
    private val syncOutcomeFlow = MutableStateFlow<SyncOutcome>(SyncOutcome.Idle)

    private val _activeSheet = MutableStateFlow<ActiveSheet?>(null)
    val activeSheet: StateFlow<ActiveSheet?> = _activeSheet

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val uiState: StateFlow<KasKuUiState> = combine(
        repository.walletSummariesFlow,
        repository.transactionItemsFlow,
        repository.syncPreferencesFlow,
        filterState,
        syncOutcomeFlow
    ) { wallets, transactions, syncPrefs, filter, syncOutcome ->
        val totalBalance = wallets.sumOf { it.currentBalance }

        val (targetYear, targetMonth) = filter.selectedMonthYear
        val cal = Calendar.getInstance()
        val monthTransactions = transactions.filter { item ->
            cal.timeInMillis = item.transaction.timestamp
            cal.get(Calendar.YEAR) == targetYear && cal.get(Calendar.MONTH) == targetMonth
        }

        val monthlyIncome = monthTransactions
            .filter { it.transaction.type == TransactionType.INCOME }
            .sumOf { it.transaction.amount }
        val monthlyExpense = monthTransactions
            .filter { it.transaction.type == TransactionType.EXPENSE }
            .sumOf { it.transaction.amount }
        val monthlyTransferVolume = monthTransactions
            .filter { it.transaction.type == TransactionType.TRANSFER }
            .sumOf { it.transaction.amount }

        val expenseByCategory = monthTransactions
            .filter { it.transaction.type == TransactionType.EXPENSE }
            .groupBy { it.transaction.category }
            .mapValues { (_, list) -> list.sumOf { it.transaction.amount } }
            .entries
            .sortedByDescending { it.value }
            .map { (cat, sum) ->
                CategorySpend(
                    category = cat,
                    total = sum,
                    share = if (monthlyExpense > 0L) sum.toFloat() / monthlyExpense.toFloat() else 0f
                )
            }

        val query = filter.searchQuery.trim().lowercase()
        val filtered = transactions.filter { item ->
            val tx = item.transaction
            val matchesType = filter.filterType == null || tx.type == filter.filterType
            val matchesWallet = filter.filterWalletId == null ||
                tx.walletId == filter.filterWalletId ||
                tx.targetWalletId == filter.filterWalletId
            val matchesQuery = query.isEmpty() ||
                tx.title.lowercase().contains(query) ||
                tx.category.lowercase().contains(query) ||
                tx.note.lowercase().contains(query) ||
                item.walletName.lowercase().contains(query) ||
                (item.targetWalletName?.lowercase()?.contains(query) == true)
            matchesType && matchesWallet && matchesQuery
        }

        KasKuUiState(
            selectedTab = filter.selectedTab,
            wallets = wallets,
            allTransactions = transactions,
            filteredTransactions = filtered,
            totalBalance = totalBalance,
            monthlyIncome = monthlyIncome,
            monthlyExpense = monthlyExpense,
            monthlyTransferVolume = monthlyTransferVolume,
            expenseBreakdown = expenseByCategory,
            selectedMonthYear = filter.selectedMonthYear,
            searchQuery = filter.searchQuery,
            filterType = filter.filterType,
            filterWalletId = filter.filterWalletId,
            syncPrefs = syncPrefs,
            syncOutcome = syncOutcome
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KasKuUiState()
    )

    fun selectTab(tab: KasKuTab) {
        filterState.value = filterState.value.copy(selectedTab = tab)
    }

    fun filterByWalletAndOpenHistory(walletId: String) {
        filterState.value = filterState.value.copy(
            selectedTab = KasKuTab.HISTORY,
            filterWalletId = walletId
        )
    }

    fun updateSearchQuery(query: String) {
        filterState.value = filterState.value.copy(searchQuery = query)
    }

    fun updateFilterType(type: TransactionType?) {
        filterState.value = filterState.value.copy(filterType = type)
    }

    fun updateFilterWallet(walletId: String?) {
        filterState.value = filterState.value.copy(filterWalletId = walletId)
    }

    fun shiftSelectedMonth(deltaMonths: Int) {
        val (year, month) = filterState.value.selectedMonthYear
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        filterState.value = filterState.value.copy(
            selectedMonthYear = cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
        )
    }

    fun openCreateWallet() {
        _activeSheet.value = ActiveSheet.WalletEditor(null)
    }

    fun openEditWallet(wallet: WalletEntity) {
        _activeSheet.value = ActiveSheet.WalletEditor(wallet)
    }

    fun requestDeleteWallet(summary: WalletSummary) {
        viewModelScope.launch {
            val count = repository.countTransactionsForWallet(summary.wallet.id)
            _activeSheet.value = ActiveSheet.DeleteWalletConfirm(summary, count)
        }
    }

    fun openTransactionEditor(
        type: TransactionType,
        editing: TransactionEntity? = null,
        preselectedWalletId: String? = null
    ) {
        if (uiState.value.wallets.isEmpty()) {
            _snackbarEvents.tryEmit("Buat minimal 1 dompet terlebih dahulu untuk mencatat transaksi.")
            _activeSheet.value = ActiveSheet.WalletEditor(null)
            return
        }
        if (editing?.type == TransactionType.TRANSFER || type == TransactionType.TRANSFER) {
            openTransferEditor(editing = editing, preselectedSourceWalletId = preselectedWalletId)
            return
        }
        _activeSheet.value = ActiveSheet.TransactionEditor(
            initialType = editing?.type ?: type,
            editing = editing,
            preselectedWalletId = preselectedWalletId
        )
    }

    fun openTransferEditor(
        editing: TransactionEntity? = null,
        preselectedSourceWalletId: String? = null
    ) {
        if (uiState.value.wallets.size < 2) {
            _snackbarEvents.tryEmit("Tambahkan minimal 2 dompet untuk melakukan transfer antar dompet.")
            _activeSheet.value = ActiveSheet.WalletEditor(null)
            return
        }
        _activeSheet.value = ActiveSheet.TransferEditor(
            editing = editing,
            preselectedSourceWalletId = preselectedSourceWalletId
        )
    }

    fun dismissSheet() {
        _activeSheet.value = null
    }

    fun saveWallet(
        editingId: String?,
        name: String,
        type: WalletType,
        initialBalance: Long,
        colorHex: Long,
        iconKey: String,
        note: String
    ) {
        viewModelScope.launch {
            val result = if (editingId == null) {
                repository.createWallet(name, type, initialBalance, colorHex, iconKey, note)
            } else {
                repository.updateWallet(editingId, name, type, initialBalance, colorHex, iconKey, note)
            }
            result.onSuccess {
                _activeSheet.value = null
                _snackbarEvents.tryEmit(
                    if (editingId == null) "Dompet '${it.name}' berhasil ditambahkan."
                    else "Dompet '${it.name}' diperbarui."
                )
                runAutoSyncSilently()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.message ?: "Gagal menyimpan dompet.")
            }
        }
    }

    fun confirmDeleteWallet(walletId: String, walletName: String) {
        viewModelScope.launch {
            val result = repository.deleteWallet(walletId)
            result.onSuccess {
                if (filterState.value.filterWalletId == walletId) {
                    filterState.value = filterState.value.copy(filterWalletId = null)
                }
                _activeSheet.value = null
                _snackbarEvents.tryEmit("Dompet '$walletName' berhasil dihapus.")
                runAutoSyncSilently()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.message ?: "Gagal menghapus dompet.")
            }
        }
    }

    fun saveIncomeOrExpense(
        editingId: String?,
        type: TransactionType,
        amount: Long,
        walletId: String,
        category: String,
        title: String,
        note: String,
        timestamp: Long
    ) {
        viewModelScope.launch {
            val result = repository.saveIncomeOrExpense(
                id = editingId,
                type = type,
                amount = amount,
                walletId = walletId,
                category = category,
                title = title,
                note = note,
                timestamp = timestamp
            )
            result.onSuccess {
                _activeSheet.value = null
                val label = if (type == TransactionType.INCOME) "Pemasukan" else "Pengeluaran"
                _snackbarEvents.tryEmit(
                    if (editingId == null) "$label berhasil dicatat." else "$label berhasil diperbarui."
                )
                runAutoSyncSilently()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.message ?: "Gagal menyimpan transaksi.")
            }
        }
    }

    fun saveTransfer(
        editingId: String?,
        sourceWalletId: String,
        targetWalletId: String,
        amount: Long,
        adminFee: Long,
        title: String,
        note: String,
        timestamp: Long
    ) {
        viewModelScope.launch {
            val result = repository.saveTransfer(
                id = editingId,
                sourceWalletId = sourceWalletId,
                targetWalletId = targetWalletId,
                amount = amount,
                adminFee = adminFee,
                title = title,
                note = note,
                timestamp = timestamp
            )
            result.onSuccess {
                _activeSheet.value = null
                _snackbarEvents.tryEmit(
                    if (editingId == null) "Transfer antar dompet berhasil dicatat."
                    else "Transfer berhasil diperbarui."
                )
                runAutoSyncSilently()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.message ?: "Gagal menyimpan transfer.")
            }
        }
    }

    fun deleteTransaction(transactionId: String) {
        viewModelScope.launch {
            repository.deleteTransaction(transactionId)
            _activeSheet.value = null
            _snackbarEvents.tryEmit("Transaksi dihapus.")
            runAutoSyncSilently()
        }
    }

    fun toggleHideBalances() {
        viewModelScope.launch {
            val next = !uiState.value.syncPrefs.hideBalances
            repository.setHideBalances(next)
        }
    }

    fun setAutoSyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoSyncEnabled(enabled)
        }
    }

    fun onDriveFileSelected(uri: Uri) {
        viewModelScope.launch {
            syncOutcomeFlow.value = SyncOutcome.Syncing
            val outcome = repository.linkDriveFileAndSync(uri)
            syncOutcomeFlow.value = outcome
            when (outcome) {
                is SyncOutcome.Success -> _snackbarEvents.tryEmit(outcome.message)
                is SyncOutcome.Error -> _snackbarEvents.tryEmit(outcome.message)
                else -> Unit
            }
        }
    }

    fun syncWithDriveNow() {
        viewModelScope.launch {
            syncOutcomeFlow.value = SyncOutcome.Syncing
            val outcome = repository.syncNow()
            syncOutcomeFlow.value = outcome
            when (outcome) {
                is SyncOutcome.Success -> _snackbarEvents.tryEmit(outcome.message)
                is SyncOutcome.Error -> _snackbarEvents.tryEmit(outcome.message)
                else -> Unit
            }
        }
    }

    fun unlinkDriveFile() {
        viewModelScope.launch {
            repository.unlinkDriveFile()
            syncOutcomeFlow.value = SyncOutcome.Idle
            _snackbarEvents.tryEmit("Tautan file Google Drive diputuskan. Data lokal tetap aman.")
        }
    }

    private suspend fun runAutoSyncSilently() {
        val outcome = repository.triggerAutoSyncIfEnabled() ?: return
        syncOutcomeFlow.value = outcome
    }
}
