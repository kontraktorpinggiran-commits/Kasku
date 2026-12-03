package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.ui.CategorySpend
import com.example.ui.KasKuUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.CobaltTransfer
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.util.Formatters

@Composable
fun HistoryScreen(
    uiState: KasKuUiState,
    onShiftMonth: (Int) -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterTypeChange: (TransactionType?) -> Unit,
    onFilterWalletChange: (String?) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val masked = uiState.syncPrefs.hideBalances
    val grouped = remember(uiState.filteredTransactions) {
        uiState.filteredTransactions.groupBy { Formatters.formatDateHeader(it.transaction.timestamp) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MonthlyOverviewCard(
                uiState = uiState,
                masked = masked,
                onShiftMonth = onShiftMonth
            )
        }

        if (uiState.expenseBreakdown.isNotEmpty()) {
            item {
                ExpenseBreakdownCard(
                    breakdown = uiState.expenseBreakdown.take(5),
                    masked = masked
                )
            }
        }

        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari transaksi, kategori, atau dompet...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Cari"
                    )
                },
                trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Bersihkan pencarian"
                            )
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = uiState.filterType == null,
                        onClick = { onFilterTypeChange(null) },
                        label = { Text("Semua") },
                        modifier = Modifier.testTag("filter_type_all")
                    )
                }
                items(TransactionType.entries) { type ->
                    FilterChip(
                        selected = uiState.filterType == type,
                        onClick = {
                            onFilterTypeChange(if (uiState.filterType == type) null else type)
                        },
                        label = { Text(type.labelId) },
                        modifier = Modifier.testTag("filter_type_${type.name.lowercase()}")
                    )
                }
            }
        }

        if (uiState.wallets.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.filterWalletId == null,
                            onClick = { onFilterWalletChange(null) },
                            label = { Text("Semua Dompet") }
                        )
                    }
                    items(uiState.wallets, key = { it.wallet.id }) { summary ->
                        FilterChip(
                            selected = uiState.filterWalletId == summary.wallet.id,
                            onClick = {
                                onFilterWalletChange(
                                    if (uiState.filterWalletId == summary.wallet.id) null else summary.wallet.id
                                )
                            },
                            label = { Text(summary.wallet.name) }
                        )
                    }
                }
            }
        }

        if (uiState.filteredTransactions.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.SearchOff,
                    title = "Tidak Ada Transaksi",
                    description = if (uiState.allTransactions.isEmpty()) {
                        "Belum ada transaksi atau transfer yang tercatat."
                    } else {
                        "Coba ubah filter dompet, tipe transaksi, atau kata kunci pencarian."
                    }
                )
            }
        } else {
            grouped.forEach { (dateLabel, itemsForDate) ->
                item(key = "hist_hdr_$dateLabel") {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(itemsForDate, key = { it.transaction.id }) { item ->
                    TransactionRowCard(
                        item = item,
                        masked = masked,
                        onClick = { onEditTransaction(item.transaction) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyOverviewCard(
    uiState: KasKuUiState,
    masked: Boolean,
    onShiftMonth: (Int) -> Unit
) {
    val monthTitle = Formatters.formatMonthYear(
        uiState.selectedMonthYear.first,
        uiState.selectedMonthYear.second
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onShiftMonth(-1) },
                    modifier = Modifier.testTag("history_prev_month")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Bulan sebelumnya"
                    )
                }
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(
                    onClick = { onShiftMonth(1) },
                    modifier = Modifier.testTag("history_next_month")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Bulan berikutnya"
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricBox(
                    label = "Masuk",
                    value = Formatters.formatRupiahCompact(uiState.monthlyIncome, masked = masked),
                    color = EmeraldVibrant,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "Keluar",
                    value = Formatters.formatRupiahCompact(uiState.monthlyExpense, masked = masked),
                    color = CoralExpense,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "Transfer",
                    value = Formatters.formatRupiahCompact(uiState.monthlyTransferVolume, masked = masked),
                    color = CobaltTransfer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.09f))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ExpenseBreakdownCard(
    breakdown: List<CategorySpend>,
    masked: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Pengeluaran Terbesar Bulan Ini",
                style = MaterialTheme.typography.titleSmall
            )
            breakdown.forEach { entry ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = entry.category,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${Formatters.formatRupiah(entry.total, masked = masked)} (${(entry.share * 100).toInt()}%)",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = SpaceGroteskFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(entry.share.coerceIn(0.04f, 1f))
                                .height(7.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(CoralExpense)
                        )
                    }
                }
            }
        }
    }
}
