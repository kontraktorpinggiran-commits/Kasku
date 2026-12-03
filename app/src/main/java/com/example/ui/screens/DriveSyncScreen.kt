package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToDrive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.sync.SyncOutcome
import com.example.ui.KasKuUiState
import com.example.ui.theme.CobaltTransfer
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.EmeraldVibrant
import com.example.ui.util.Formatters

@Composable
fun DriveSyncScreen(
    uiState: KasKuUiState,
    onCreateDriveSyncFile: () -> Unit,
    onOpenExistingDriveSyncFile: () -> Unit,
    onSyncNow: () -> Unit,
    onToggleAutoSync: (Boolean) -> Unit,
    onUnlinkDriveFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.syncPrefs
    val isLinked = !prefs.linkedFileUri.isNullOrBlank()
    val isSyncing = uiState.syncOutcome is SyncOutcome.Syncing

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sync_cloud_art_1796271842003),
                        contentDescription = "Ilustrasi sinkronisasi dompet ke Google Drive",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                    )
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = if (isLinked) EmeraldVibrant.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isLinked) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = if (isLinked) EmeraldVibrant else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isLinked) "Google Drive Terhubung" else "Belum Terhubung",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isLinked) EmeraldVibrant else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Sinkronisasi Lintas Perangkat via Google Drive",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Simpan seluruh akun dompet, transaksi pemasukan/pengeluaran, dan catatan transfer ke satu file JSON di Google Drive Anda agar dapat diakses dan digabung otomatis dari perangkat lain.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (isLinked) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "File Tertaut: ${prefs.linkedFileName ?: "KasKu_Sync.json"}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = prefs.lastSyncedAt?.let {
                                            "Sinkronisasi terakhir: ${Formatters.formatShortDateTime(it)}"
                                        } ?: "Belum pernah disinkronkan",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.syncOutcome !is SyncOutcome.Idle) {
            item {
                SyncStatusBanner(outcome = uiState.syncOutcome)
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isLinked) "Kontrol Sinkronisasi" else "Mulai Hubungkan Google Drive",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (isLinked) {
                        Button(
                            onClick = onSyncNow,
                            enabled = !isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("sync_now_button")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Sync,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isSyncing) "Menyinkronkan..." else "Sinkronkan Sekarang (2-Arah)")
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Sinkronisasi Otomatis",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Perbarui file Drive setiap kali ada perubahan dompet atau transaksi.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = prefs.autoSyncEnabled,
                                onCheckedChange = onToggleAutoSync,
                                modifier = Modifier.testTag("auto_sync_switch")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenExistingDriveSyncFile,
                                enabled = !isSyncing,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("change_drive_file_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ganti File")
                            }
                            TextButton(
                                onClick = onUnlinkDriveFile,
                                enabled = !isSyncing,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("unlink_drive_file_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LinkOff,
                                    contentDescription = null,
                                    tint = CoralExpense,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Putuskan", color = CoralExpense)
                            }
                        }
                    } else {
                        Button(
                            onClick = onCreateDriveSyncFile,
                            enabled = !isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("create_drive_sync_file_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddToDrive,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buat File Sync Baru di Drive")
                        }

                        OutlinedButton(
                            onClick = onOpenExistingDriveSyncFile,
                            enabled = !isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("open_drive_sync_file_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pilih File Sync yang Sudah Ada")
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Devices,
                            contentDescription = null,
                            tint = CobaltTransfer
                        )
                        Text(
                            text = "Cara Pakai di Banyak Perangkat",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    GuideStep(
                        number = "1",
                        text = "Di perangkat pertama, tekan \"Buat File Sync Baru di Drive\" lalu pilih lokasi Google Drive Anda (nama default: KasKu_Sync.json)."
                    )
                    GuideStep(
                        number = "2",
                        text = "Di perangkat kedua (HP lain atau tablet), tekan \"Pilih File Sync yang Sudah Ada\" lalu buka file KasKu_Sync.json yang sama di Google Drive."
                    )
                    GuideStep(
                        number = "3",
                        text = "KasKu melakukan penggabungan 2-arah berbasis waktu perubahan terakhir sehingga dompet, transaksi, transfer, dan penghapusan tetap konsisten tanpa duplikat."
                    )
                }
            }
        }
    }
}

@Composable
private fun SyncStatusBanner(outcome: SyncOutcome) {
    val (bg, tint, icon, text) = when (outcome) {
        is SyncOutcome.Syncing -> Quad(
            CobaltTransfer.copy(alpha = 0.10f),
            CobaltTransfer,
            Icons.Rounded.CloudSync,
            "Menyinkronkan data dengan file Google Drive..."
        )
        is SyncOutcome.Success -> Quad(
            EmeraldVibrant.copy(alpha = 0.12f),
            EmeraldVibrant,
            Icons.Rounded.CheckCircle,
            outcome.message
        )
        is SyncOutcome.Error -> Quad(
            CoralExpense.copy(alpha = 0.12f),
            CoralExpense,
            Icons.Rounded.ErrorOutline,
            outcome.message
        )
        SyncOutcome.Idle -> return
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun GuideStep(number: String, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
