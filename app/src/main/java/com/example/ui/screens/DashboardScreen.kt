package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.ui.KasKuUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.WalletMiniCard
import com.example.ui.theme.CobaltTransfer
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HeroEmeraldEnd
import com.example.ui.theme.HeroEmeraldMid
import com.example.ui.theme.HeroEmeraldStart
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.util.Formatters

@Composable
fun DashboardScreen(
    uiState: KasKuUiState,
    onToggleMask: () -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onOpenTransfer: () -> Unit,
    onAddWallet: () -> Unit,
    onOpenAllWallets: () -> Unit,
    onOpenWalletHistory: (String) -> Unit,
    onOpenAllHistory: () -> Unit,
    onOpenSyncTab: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val masked = uiState.syncPrefs.hideBalances
    val recentTransactions = remember(uiState.allTransactions) {
        uiState.allTransactions.take(12)
    }
    val groupedRecent = remember(recentTransactions) {
        recentTransactions.groupBy { Formatters.formatDateHeader(it.transaction.timestamp) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            NetWorthHeroCard(
                uiState = uiState,
                masked = masked,
                onToggleMask = onToggleMask,
                onOpenSyncTab = onOpenSyncTab
            )
        }

        item {
            QuickActionsRow(
                onAddIncome = onAddIncome,
                onAddExpense = onAddExpense,
                onOpenTransfer = onOpenTransfer
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Dompet Saya (${uiState.wallets.size})",
                    actionLabel = "Kelola",
                    onActionClick = onOpenAllWallets,
                    actionTestTag = "manage_wallets_button"
                )
                if (uiState.wallets.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = "Belum Ada Dompet Keuangan",
                        description = "Tambahkan dompet tunai, rekening bank, atau e-wallet agar pencatatan dan transfer antar akun rapi.",
                        ctaLabel = "Buat Dompet Pertama",
                        onCtaClick = onAddWallet,
                        ctaTestTag = "create_first_wallet_button"
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.wallets, key = { it.wallet.id }) { summary ->
                            WalletMiniCard(
                                summary = summary,
                                masked = masked,
                                onClick = { onOpenWalletHistory(summary.wallet.id) }
                            )
                        }
                        item {
                            AddWalletTileCard(onClick = onAddWallet)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Transaksi Terbaru",
                actionLabel = if (uiState.allTransactions.isNotEmpty()) "Lihat Semua" else null,
                onActionClick = onOpenAllHistory,
                actionTestTag = "view_all_history_button"
            )
        }

        if (recentTransactions.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.ReceiptLong,
                    title = "Catatan Masih Kosong",
                    description = "Catat pemasukan, pengeluaran, atau transfer antar dompet pertamamu melalui tombol cepat di atas."
                )
            }
        } else {
            groupedRecent.forEach { (dateLabel, itemsForDate) ->
                item(key = "header_$dateLabel") {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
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
private fun NetWorthHeroCard(
    uiState: KasKuUiState,
    masked: Boolean,
    onToggleMask: () -> Unit,
    onOpenSyncTab: () -> Unit
) {
    val isDriveLinked = !uiState.syncPrefs.linkedFileUri.isNullOrBlank()
    val monthLabel = Formatters.formatMonthYear(
        uiState.selectedMonthYear.first,
        uiState.selectedMonthYear.second
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(HeroEmeraldStart, HeroEmeraldMid, HeroEmeraldEnd)
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = GoldAccent.copy(alpha = 0.14f),
                radius = w * 0.38f,
                center = Offset(w * 0.92f, h * 0.12f)
            )
            val contour = Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.28f, h * 0.54f, w * 0.62f, h * 0.94f, w, h * 0.64f)
            }
            drawPath(
                path = contour,
                color = Color.White.copy(alpha = 0.08f),
                style = Stroke(width = 3f)
            )
            val contour2 = Path().apply {
                moveTo(0f, h * 0.88f)
                cubicTo(w * 0.35f, h * 0.70f, w * 0.68f, h * 1.05f, w, h * 0.80f)
            }
            drawPath(
                path = contour2,
                color = GoldAccent.copy(alpha = 0.12f),
                style = Stroke(width = 2f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Total Saldo",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                    IconButton(
                        onClick = onToggleMask,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("toggle_balance_visibility")
                    ) {
                        Icon(
                            imageVector = if (masked) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (masked) "Tampilkan saldo" else "Sembunyikan saldo",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .testTag("hero_drive_status_pill")
                        .clip(RoundedCornerShape(99.dp))
                        .clickable(onClick = onOpenSyncTab)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isDriveLinked) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                            contentDescription = "Status Google Drive",
                            tint = if (isDriveLinked) Color(0xFF7AF0C5) else Color(0xFFFFD699),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isDriveLinked) "Drive Aktif" else "Hubungkan Drive",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            Text(
                text = Formatters.formatRupiah(uiState.totalBalance, masked = masked),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                modifier = Modifier.testTag("total_balance_text")
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ringkasan $monthLabel",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.68f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroStatPill(
                    label = "Pemasukan",
                    value = Formatters.formatRupiahCompact(uiState.monthlyIncome, masked = masked),
                    icon = Icons.Rounded.ArrowDownward,
                    accent = Color(0xFF7AF0C5),
                    modifier = Modifier.weight(1f)
                )
                HeroStatPill(
                    label = "Pengeluaran",
                    value = Formatters.formatRupiahCompact(uiState.monthlyExpense, masked = masked),
                    icon = Icons.Rounded.ArrowUpward,
                    accent = Color(0xFFFF9BA4),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.11f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onOpenTransfer: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickActionButton(
            label = "Pemasukan",
            icon = Icons.Rounded.ArrowDownward,
            accent = EmeraldVibrant,
            onClick = onAddIncome,
            testTag = "quick_action_income",
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            label = "Pengeluaran",
            icon = Icons.Rounded.ArrowUpward,
            accent = CoralExpense,
            onClick = onAddExpense,
            testTag = "quick_action_expense",
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            label = "Transfer",
            icon = Icons.Rounded.SwapHoriz,
            accent = CobaltTransfer,
            onClick = onOpenTransfer,
            testTag = "quick_action_transfer",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AddWalletTileCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(126.dp)
            .height(126.dp)
            .testTag("dashboard_add_wallet_card")
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Tambah Dompet",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Dompet Baru",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
