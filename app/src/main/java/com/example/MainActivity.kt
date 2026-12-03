package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.TransactionType
import com.example.ui.ActiveSheet
import com.example.ui.KasKuTab
import com.example.ui.KasKuViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DriveSyncScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.WalletsScreen
import com.example.ui.sheets.DeleteWalletConfirmDialog
import com.example.ui.sheets.TransactionEditorSheet
import com.example.ui.sheets.TransferEditorSheet
import com.example.ui.sheets.WalletEditorSheet
import com.example.ui.theme.KasKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KasKuTheme {
                KasKuApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasKuApp(viewModel: KasKuViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeSheet by viewModel.activeSheet.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = uiState.selectedTab != KasKuTab.DASHBOARD) {
        viewModel.selectTab(KasKuTab.DASHBOARD)
    }

    val persistAndLinkUri: (Uri?) -> Unit = { uri ->
        if (uri != null) {
            try {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flags)
            } catch (_: SecurityException) {
                // Provider may not grant persistable permission; still attempt sync immediately.
            }
            viewModel.onDriveFileSelected(uri)
        }
    }

    val createDriveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
        onResult = persistAndLinkUri
    )

    val openDriveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = persistAndLinkUri
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (uiState.selectedTab) {
                                KasKuTab.DASHBOARD -> "KasKu"
                                KasKuTab.WALLETS -> "Dompet Keuangan"
                                KasKuTab.HISTORY -> "Riwayat & Analitik"
                                KasKuTab.SYNC -> "Sinkronisasi Drive"
                            },
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    actions = {
                        if (uiState.selectedTab == KasKuTab.DASHBOARD || uiState.selectedTab == KasKuTab.WALLETS) {
                            IconButton(
                                onClick = { viewModel.openTransferEditor() },
                                modifier = Modifier.testTag("topbar_transfer_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = "Transfer antar dompet"
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        KasKuTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                when (uiState.selectedTab) {
                    KasKuTab.DASHBOARD, KasKuTab.HISTORY -> {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openTransactionEditor(TransactionType.EXPENSE) },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Catat") },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_transaction")
                        )
                    }
                    KasKuTab.WALLETS -> {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openCreateWallet() },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Dompet") },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_wallet")
                        )
                    }
                    KasKuTab.SYNC -> Unit
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        KasKuTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier.widthIn(max = 760.dp)
                    when (uiState.selectedTab) {
                        KasKuTab.DASHBOARD -> DashboardScreen(
                            uiState = uiState,
                            onToggleMask = { viewModel.toggleHideBalances() },
                            onAddIncome = { viewModel.openTransactionEditor(TransactionType.INCOME) },
                            onAddExpense = { viewModel.openTransactionEditor(TransactionType.EXPENSE) },
                            onOpenTransfer = { viewModel.openTransferEditor() },
                            onAddWallet = { viewModel.openCreateWallet() },
                            onOpenAllWallets = { viewModel.selectTab(KasKuTab.WALLETS) },
                            onOpenWalletHistory = { viewModel.filterByWalletAndOpenHistory(it) },
                            onOpenAllHistory = { viewModel.selectTab(KasKuTab.HISTORY) },
                            onOpenSyncTab = { viewModel.selectTab(KasKuTab.SYNC) },
                            onEditTransaction = { tx -> viewModel.openTransactionEditor(tx.type, editing = tx) },
                            modifier = contentModifier
                        )

                        KasKuTab.WALLETS -> WalletsScreen(
                            uiState = uiState,
                            onCreateWallet = { viewModel.openCreateWallet() },
                            onEditWallet = { viewModel.openEditWallet(it) },
                            onDeleteWallet = { viewModel.requestDeleteWallet(it) },
                            onTransferFromWallet = { walletId ->
                                viewModel.openTransferEditor(preselectedSourceWalletId = walletId)
                            },
                            onOpenWalletHistory = { viewModel.filterByWalletAndOpenHistory(it) },
                            modifier = contentModifier
                        )

                        KasKuTab.HISTORY -> HistoryScreen(
                            uiState = uiState,
                            onShiftMonth = { viewModel.shiftSelectedMonth(it) },
                            onSearchChange = { viewModel.updateSearchQuery(it) },
                            onFilterTypeChange = { viewModel.updateFilterType(it) },
                            onFilterWalletChange = { viewModel.updateFilterWallet(it) },
                            onEditTransaction = { tx -> viewModel.openTransactionEditor(tx.type, editing = tx) },
                            modifier = contentModifier
                        )

                        KasKuTab.SYNC -> DriveSyncScreen(
                            uiState = uiState,
                            onCreateDriveSyncFile = {
                                createDriveFileLauncher.launch("KasKu_Sync.json")
                            },
                            onOpenExistingDriveSyncFile = {
                                openDriveFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            onSyncNow = { viewModel.syncWithDriveNow() },
                            onToggleAutoSync = { viewModel.setAutoSyncEnabled(it) },
                            onUnlinkDriveFile = { viewModel.unlinkDriveFile() },
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }

    when (val sheet = activeSheet) {
        is ActiveSheet.WalletEditor -> {
            WalletEditorSheet(
                editing = sheet.wallet,
                onDismiss = { viewModel.dismissSheet() },
                onSave = { id, name, type, balance, colorHex, iconKey, note ->
                    viewModel.saveWallet(id, name, type, balance, colorHex, iconKey, note)
                }
            )
        }

        is ActiveSheet.TransactionEditor -> {
            TransactionEditorSheet(
                wallets = uiState.wallets,
                initialType = sheet.initialType,
                editing = sheet.editing,
                preselectedWalletId = sheet.preselectedWalletId,
                onDismiss = { viewModel.dismissSheet() },
                onSave = { id, type, amount, walletId, category, title, note, timestamp ->
                    viewModel.saveIncomeOrExpense(id, type, amount, walletId, category, title, note, timestamp)
                },
                onDelete = { id -> viewModel.deleteTransaction(id) }
            )
        }

        is ActiveSheet.TransferEditor -> {
            TransferEditorSheet(
                wallets = uiState.wallets,
                editing = sheet.editing,
                preselectedSourceId = sheet.preselectedSourceWalletId,
                onDismiss = { viewModel.dismissSheet() },
                onSave = { id, src, dst, amount, fee, title, note, timestamp ->
                    viewModel.saveTransfer(id, src, dst, amount, fee, title, note, timestamp)
                },
                onDelete = { id -> viewModel.deleteTransaction(id) }
            )
        }

        is ActiveSheet.DeleteWalletConfirm -> {
            DeleteWalletConfirmDialog(
                summary = sheet.wallet,
                affectedTransactionsCount = sheet.affectedTransactionsCount,
                onDismiss = { viewModel.dismissSheet() },
                onConfirm = {
                    viewModel.confirmDeleteWallet(sheet.wallet.wallet.id, sheet.wallet.wallet.name)
                }
            )
        }

        null -> Unit
    }
}

private fun tabIcon(tab: KasKuTab, selected: Boolean): ImageVector = when (tab) {
    KasKuTab.DASHBOARD -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
    KasKuTab.WALLETS -> if (selected) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
    KasKuTab.HISTORY -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
    KasKuTab.SYNC -> if (selected) Icons.Rounded.CloudSync else Icons.Outlined.CloudSync
}
