package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.WalletEntity
import com.example.data.local.WalletType
import com.example.data.model.FinancePresets
import com.example.data.model.WalletSummary
import com.example.ui.theme.CobaltTransfer
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TerracottaWarm
import com.example.ui.util.Formatters

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WalletEditorSheet(
    editing: WalletEntity?,
    onDismiss: () -> Unit,
    onSave: (
        editingId: String?,
        name: String,
        type: WalletType,
        initialBalance: Long,
        colorHex: Long,
        iconKey: String,
        note: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var selectedType by remember(editing) { mutableStateOf(editing?.type ?: WalletType.CASH) }
    var balanceText by remember(editing) {
        mutableStateOf(if (editing != null && editing.initialBalance != 0L) editing.initialBalance.toString() else "")
    }
    var selectedColor by remember(editing) {
        mutableLongStateOf(editing?.colorHex ?: FinancePresets.walletColors.first())
    }
    var selectedIcon by remember(editing) {
        mutableStateOf(editing?.iconKey ?: FinancePresets.walletIcons.first().first)
    }
    var note by remember(editing) { mutableStateOf(editing?.note ?: "") }
    var nameError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editing == null) "Tambah Dompet Baru" else "Edit Dompet",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it.take(40)
                    nameError = false
                },
                label = { Text("Nama Dompet / Akun") },
                placeholder = { Text("Contoh: Tunai, BCA Utama, GoPay") },
                singleLine = true,
                isError = nameError,
                supportingText = if (nameError) {
                    { Text("Nama dompet wajib diisi") }
                } else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wallet_name_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Jenis Akun",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WalletType.entries.forEach { walletType ->
                        FilterChip(
                            selected = selectedType == walletType,
                            onClick = {
                                selectedType = walletType
                                selectedIcon = when (walletType) {
                                    WalletType.CASH -> "wallet"
                                    WalletType.BANK -> "bank"
                                    WalletType.EWALLET -> "ewallet"
                                    WalletType.SAVINGS -> "savings"
                                    WalletType.INVESTMENT -> "investment"
                                    WalletType.CREDIT -> "credit"
                                }
                            },
                            label = { Text(walletType.labelId) },
                            modifier = Modifier.testTag("wallet_type_${walletType.name.lowercase()}")
                        )
                    }
                }
            }

            val parsedBalance = Formatters.parseRupiahInput(balanceText)
            OutlinedTextField(
                value = balanceText,
                onValueChange = { input ->
                    balanceText = input.filter { it.isDigit() }.take(13)
                },
                label = { Text("Saldo Awal (Rp)") },
                placeholder = { Text("0") },
                prefix = { Text("Rp ") },
                supportingText = {
                    Text("Pratinjau: ${Formatters.formatRupiah(parsedBalance)}")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wallet_initial_balance_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Warna Kartu",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FinancePresets.walletColors.forEach { hex ->
                        val isSelected = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .then(
                                    if (isSelected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Warna terpilih",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(120) },
                label = { Text("Catatan (Opsional)") },
                placeholder = { Text("Misal: Rekening operasional harian") },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wallet_note_input")
            )

            Button(
                onClick = {
                    if (name.trim().isEmpty()) {
                        nameError = true
                        return@Button
                    }
                    onSave(
                        editing?.id,
                        name.trim(),
                        selectedType,
                        parsedBalance,
                        selectedColor,
                        selectedIcon,
                        note.trim()
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_wallet_button")
            ) {
                Text(if (editing == null) "Simpan Dompet" else "Perbarui Dompet")
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransferEditorSheet(
    wallets: List<WalletSummary>,
    editing: TransactionEntity?,
    preselectedSourceId: String?,
    onDismiss: () -> Unit,
    onSave: (
        editingId: String?,
        sourceWalletId: String,
        targetWalletId: String,
        amount: Long,
        adminFee: Long,
        title: String,
        note: String,
        timestamp: Long
    ) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialSource = editing?.walletId
        ?: preselectedSourceId
        ?: wallets.firstOrNull()?.wallet?.id.orEmpty()
    val initialTarget = editing?.targetWalletId
        ?: wallets.firstOrNull { it.wallet.id != initialSource }?.wallet?.id.orEmpty()

    var sourceId by remember(editing, preselectedSourceId) { mutableStateOf(initialSource) }
    var targetId by remember(editing, preselectedSourceId) { mutableStateOf(initialTarget) }
    var amountText by remember(editing) {
        mutableStateOf(if (editing != null && editing.amount > 0L) editing.amount.toString() else "")
    }
    var adminFeeText by remember(editing) {
        mutableStateOf(if (editing != null && editing.adminFee > 0L) editing.adminFee.toString() else "")
    }
    var note by remember(editing) { mutableStateOf(editing?.note ?: "") }
    var timestamp by remember(editing) { mutableLongStateOf(editing?.timestamp ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    val sourceSummary = wallets.firstOrNull { it.wallet.id == sourceId }
    val targetSummary = wallets.firstOrNull { it.wallet.id == targetId }
    val amount = Formatters.parseRupiahInput(amountText)
    val adminFee = Formatters.parseRupiahInput(adminFeeText)

    // For balance preview, undo existing editing effect if editing the same transfer
    val effectiveSourceBefore = if (editing != null && editing.walletId == sourceId) {
        (sourceSummary?.currentBalance ?: 0L) + editing.amount + editing.adminFee
    } else {
        sourceSummary?.currentBalance ?: 0L
    }
    val effectiveTargetBefore = if (editing != null && editing.targetWalletId == targetId) {
        (targetSummary?.currentBalance ?: 0L) - editing.amount
    } else {
        targetSummary?.currentBalance ?: 0L
    }
    val previewSourceAfter = effectiveSourceBefore - amount - adminFee
    val previewTargetAfter = effectiveTargetBefore + amount

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editing == null) "Transfer Antar Dompet" else "Edit Transfer",
                    style = MaterialTheme.typography.headlineSmall
                )
                if (editing != null && onDelete != null) {
                    IconButton(
                        onClick = { onDelete(editing.id) },
                        modifier = Modifier.testTag("delete_transfer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus transfer",
                            tint = CoralExpense
                        )
                    }
                }
            }

            // Source wallet selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Dari Dompet (Asal)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    wallets.forEach { item ->
                        val selected = item.wallet.id == sourceId
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (item.wallet.id == targetId) {
                                    targetId = sourceId
                                }
                                sourceId = item.wallet.id
                            },
                            label = {
                                Text("${item.wallet.name} (${Formatters.formatRupiahCompact(item.currentBalance)})")
                            },
                            modifier = Modifier.testTag("transfer_source_${item.wallet.id}")
                        )
                    }
                }
            }

            // Swap button row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        val prevSource = sourceId
                        sourceId = targetId
                        targetId = prevSource
                    },
                    modifier = Modifier.testTag("swap_transfer_wallets_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Tukar dompet asal dan tujuan",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tukar Arah Transfer")
                }
            }

            // Target wallet selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Ke Dompet (Tujuan)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    wallets.forEach { item ->
                        val selected = item.wallet.id == targetId
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (item.wallet.id == sourceId) {
                                    sourceId = targetId
                                }
                                targetId = item.wallet.id
                            },
                            label = {
                                Text("${item.wallet.name} (${Formatters.formatRupiahCompact(item.currentBalance)})")
                            },
                            modifier = Modifier.testTag("transfer_target_${item.wallet.id}")
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    amountText = input.filter { it.isDigit() }.take(13)
                    amountError = false
                },
                label = { Text("Nominal Transfer (Rp)") },
                prefix = { Text("Rp ") },
                isError = amountError,
                supportingText = {
                    if (amountError) Text("Masukkan nominal transfer lebih dari Rp0")
                    else Text("Nominal: ${Formatters.formatRupiah(amount)}")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transfer_amount_input")
            )

            // Quick amount presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(50_000L to "50rb", 100_000L to "100rb", 500_000L to "500rb", 1_000_000L to "1Jt")
                    .forEach { (nominal, label) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    amountText = (amount + nominal).toString()
                                    amountError = false
                                }
                        ) {
                            Text(
                                text = "+$label",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
                            )
                        }
                    }
            }

            OutlinedTextField(
                value = adminFeeText,
                onValueChange = { input ->
                    adminFeeText = input.filter { it.isDigit() }.take(9)
                },
                label = { Text("Biaya Admin (Opsional)") },
                placeholder = { Text("0 (misal: 2500 untuk BI-FAST)") },
                prefix = { Text("Rp ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transfer_admin_fee_input")
            )

            // Live dual-wallet balance impact preview
            if (sourceSummary != null && targetSummary != null && amount > 0L) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CobaltTransfer.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, CobaltTransfer.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Pratinjau Dampak Saldo",
                            style = MaterialTheme.typography.labelLarge,
                            color = CobaltTransfer
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sourceSummary.wallet.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = Formatters.formatRupiah(previewSourceAfter),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (previewSourceAfter < 0) CoralExpense else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = CobaltTransfer
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = targetSummary.wallet.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = Formatters.formatRupiah(previewTargetAfter),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = EmeraldVibrant
                                )
                            }
                        }
                        if (previewSourceAfter < 0L) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = TerracottaWarm,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Saldo dompet asal akan menjadi negatif setelah transfer ini.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TerracottaWarm
                                )
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transfer_date_picker_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tanggal: ${Formatters.formatDateOnly(timestamp)}")
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(160) },
                label = { Text("Catatan Transfer (Opsional)") },
                placeholder = { Text("Misal: Top up e-wallet bulanan") },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transfer_note_input")
            )

            Button(
                onClick = {
                    if (amount <= 0L) {
                        amountError = true
                        return@Button
                    }
                    val title = if (sourceSummary != null && targetSummary != null) {
                        "Transfer ${sourceSummary.wallet.name} → ${targetSummary.wallet.name}"
                    } else {
                        "Transfer Antar Dompet"
                    }
                    onSave(
                        editing?.id,
                        sourceId,
                        targetId,
                        amount,
                        adminFee,
                        title,
                        note.trim(),
                        timestamp
                    )
                },
                enabled = sourceId.isNotBlank() && targetId.isNotBlank() && sourceId != targetId,
                colors = ButtonDefaults.buttonColors(containerColor = CobaltTransfer),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_transfer_button")
            ) {
                Text(if (editing == null) "Catat Transfer" else "Perbarui Transfer")
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = timestamp)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { timestamp = it }
                        showDatePicker = false
                    }
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
    wallets: List<WalletSummary>,
    initialType: TransactionType,
    editing: TransactionEntity?,
    preselectedWalletId: String?,
    onDismiss: () -> Unit,
    onSave: (
        editingId: String?,
        type: TransactionType,
        amount: Long,
        walletId: String,
        category: String,
        title: String,
        note: String,
        timestamp: Long
    ) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var type by remember(editing, initialType) {
        mutableStateOf(
            if (initialType == TransactionType.INCOME) TransactionType.INCOME else TransactionType.EXPENSE
        )
    }
    val categories = if (type == TransactionType.INCOME) {
        FinancePresets.incomeCategories
    } else {
        FinancePresets.expenseCategories
    }
    var selectedCategory by remember(editing, type) {
        val current = editing?.takeIf { it.type == type }?.category
        mutableStateOf(current ?: categories.first().name)
    }
    var selectedWalletId by remember(editing, preselectedWalletId) {
        mutableStateOf(
            editing?.walletId ?: preselectedWalletId ?: wallets.firstOrNull()?.wallet?.id.orEmpty()
        )
    }
    var amountText by remember(editing) {
        mutableStateOf(if (editing != null && editing.amount > 0L) editing.amount.toString() else "")
    }
    var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
    var note by remember(editing) { mutableStateOf(editing?.note ?: "") }
    var timestamp by remember(editing) { mutableLongStateOf(editing?.timestamp ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    val amount = Formatters.parseRupiahInput(amountText)
    val accentColor = if (type == TransactionType.INCOME) EmeraldVibrant else CoralExpense

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editing == null) "Catat Transaksi" else "Edit Transaksi",
                    style = MaterialTheme.typography.headlineSmall
                )
                if (editing != null && onDelete != null) {
                    IconButton(
                        onClick = { onDelete(editing.id) },
                        modifier = Modifier.testTag("delete_transaction_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus transaksi",
                            tint = CoralExpense
                        )
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val options = listOf(TransactionType.EXPENSE to "Pengeluaran", TransactionType.INCOME to "Pemasukan")
                options.forEachIndexed { index, (txType, label) ->
                    SegmentedButton(
                        selected = type == txType,
                        onClick = {
                            type = txType
                            val nextCategories = if (txType == TransactionType.INCOME) {
                                FinancePresets.incomeCategories
                            } else {
                                FinancePresets.expenseCategories
                            }
                            if (nextCategories.none { it.name == selectedCategory }) {
                                selectedCategory = nextCategories.first().name
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                        modifier = Modifier.testTag("tx_type_${txType.name.lowercase()}")
                    ) {
                        Text(label)
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    amountText = input.filter { it.isDigit() }.take(13)
                    amountError = false
                },
                label = { Text("Nominal (Rp)") },
                prefix = { Text("Rp ") },
                isError = amountError,
                supportingText = {
                    if (amountError) Text("Masukkan nominal lebih dari Rp0")
                    else Text("Nominal: ${Formatters.formatRupiah(amount)}")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_amount_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Pilih Dompet",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    wallets.forEach { item ->
                        FilterChip(
                            selected = item.wallet.id == selectedWalletId,
                            onClick = { selectedWalletId = item.wallet.id },
                            label = {
                                Text("${item.wallet.name} (${Formatters.formatRupiahCompact(item.currentBalance)})")
                            },
                            modifier = Modifier.testTag("tx_wallet_${item.wallet.id}")
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Kategori",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.name,
                            onClick = { selectedCategory = cat.name },
                            label = { Text(cat.name) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(60) },
                label = { Text("Judul / Keterangan Singkat") },
                placeholder = { Text(selectedCategory) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_title_input")
            )

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_date_picker_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tanggal: ${Formatters.formatDateOnly(timestamp)}")
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(160) },
                label = { Text("Catatan Tambahan (Opsional)") },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_note_input")
            )

            Button(
                onClick = {
                    if (amount <= 0L) {
                        amountError = true
                        return@Button
                    }
                    onSave(
                        editing?.id,
                        type,
                        amount,
                        selectedWalletId,
                        selectedCategory,
                        title.trim().ifEmpty { selectedCategory },
                        note.trim(),
                        timestamp
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_transaction_button")
            ) {
                Text(
                    text = if (editing == null) {
                        if (type == TransactionType.INCOME) "Simpan Pemasukan" else "Simpan Pengeluaran"
                    } else {
                        "Perbarui Transaksi"
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = timestamp)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { timestamp = it }
                        showDatePicker = false
                    }
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun DeleteWalletConfirmDialog(
    summary: WalletSummary,
    affectedTransactionsCount: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = null,
                tint = CoralExpense
            )
        },
        title = { Text("Hapus Dompet '${summary.wallet.name}'?") },
        text = {
            val detail = if (affectedTransactionsCount > 0) {
                "Dompet ini memiliki $affectedTransactionsCount catatan transaksi/transfer yang terkait. Menghapus dompet ini akan ikut menghapus catatan terkait dan menyinkronkan penghapusan ke Google Drive."
            } else {
                "Dompet ini akan dihapus dari daftar akun keuangan Anda."
            }
            Text(detail)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = CoralExpense),
                modifier = Modifier.testTag("confirm_delete_wallet_button")
            ) {
                Text("Hapus Dompet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
