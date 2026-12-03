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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.WalletEntity
import com.example.data.model.WalletSummary
import com.example.ui.KasKuUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.CobaltTransfer
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.util.Formatters

@Composable
fun WalletsScreen(
    uiState: KasKuUiState,
    onCreateWallet: () -> Unit,
    onEditWallet: (WalletEntity) -> Unit,
    onDeleteWallet: (WalletSummary) -> Unit,
    onTransferFromWallet: (String?) -> Unit,
    onOpenWalletHistory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val masked = uiState.syncPrefs.hideBalances

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Total Kekayaan (${uiState.wallets.size} Akun)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = Formatters.formatRupiah(uiState.totalBalance, masked = masked),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onCreateWallet,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wallets_create_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Dompet Baru")
                        }
                        FilledTonalButton(
                            onClick = { onTransferFromWallet(null) },
                            enabled = uiState.wallets.size >= 2,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wallets_transfer_button"),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = CobaltTransfer.copy(alpha = 0.14f),
                                contentColor = CobaltTransfer
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Transfer")
                        }
                    }
                }
            }
        }

        if (uiState.wallets.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "Belum Ada Akun Dompet",
                    description = "Buat akun keuangan seperti Tunai, BCA, Mandiri, GoPay, atau Tabungan untuk melacak saldo masing-masing dan mencatat transfer antar dompet.",
                    ctaLabel = "Tambah Dompet",
                    onCtaClick = onCreateWallet,
                    ctaTestTag = "empty_add_wallet_button"
                )
            }
        } else {
            items(uiState.wallets, key = { it.wallet.id }) { summary ->
                WalletDetailCard(
                    summary = summary,
                    canTransfer = uiState.wallets.size >= 2,
                    masked = masked,
                    onEdit = { onEditWallet(summary.wallet) },
                    onDelete = { onDeleteWallet(summary) },
                    onTransfer = { onTransferFromWallet(summary.wallet.id) },
                    onHistory = { onOpenWalletHistory(summary.wallet.id) }
                )
            }
        }
    }
}

@Composable
private fun WalletDetailCard(
    summary: WalletSummary,
    canTransfer: Boolean,
    masked: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTransfer: () -> Unit,
    onHistory: () -> Unit
) {
    val accent = Color(summary.wallet.colorHex)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wallet_detail_card_${summary.wallet.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(accent)
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Formatters.walletIcon(summary.wallet.iconKey),
                            contentDescription = summary.wallet.name,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summary.wallet.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = accent.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = summary.wallet.type.labelId,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "${summary.transactionCount} transaksi",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_wallet_${summary.wallet.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit dompet ${summary.wallet.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_wallet_${summary.wallet.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus dompet ${summary.wallet.name}",
                            tint = CoralExpense
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Saldo Saat Ini",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = Formatters.formatRupiah(summary.currentBalance, masked = masked),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (summary.currentBalance < 0) CoralExpense else MaterialTheme.colorScheme.onSurface
                )

                if (summary.wallet.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = summary.wallet.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onTransfer,
                        enabled = canTransfer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("transfer_from_wallet_${summary.wallet.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Transfer")
                    }
                    OutlinedButton(
                        onClick = onHistory,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("history_wallet_${summary.wallet.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Riwayat")
                    }
                }
            }
        }
    }
}
