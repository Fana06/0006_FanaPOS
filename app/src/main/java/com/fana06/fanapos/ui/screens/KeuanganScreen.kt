package com.fana06.fanapos.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fana06.fanapos.data.model.CatatanKeuanganDto
import com.fana06.fanapos.ui.components.ActionChipButton
import com.fana06.fanapos.ui.components.ConfirmDeleteDialog
import com.fana06.fanapos.ui.components.EmptyStateBox
import com.fana06.fanapos.ui.components.ErrorBanner
import com.fana06.fanapos.ui.components.MetricCard
import com.fana06.fanapos.ui.components.SearchBarField
import com.fana06.fanapos.ui.theme.RoseError
import com.fana06.fanapos.ui.theme.SuccessGreen
import com.fana06.fanapos.ui.theme.TealSecondary
import com.fana06.fanapos.ui.viewmodel.KeuanganUiState
import com.fana06.fanapos.ui.viewmodel.KeuanganViewModel
import com.fana06.fanapos.utils.Formatters

@Composable
fun KeuanganScreen(
    uiState: KeuanganUiState,
    viewModel: KeuanganViewModel
) {
    val context = LocalContext.current
    var showFormDialog by remember { mutableStateOf(false) }
    var editingCatatan by remember { mutableStateOf<CatatanKeuanganDto?>(null) }
    var deleteTarget by remember { mutableStateOf<CatatanKeuanganDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadKeuangan()
    }

    LaunchedEffect(uiState.saveCompletedEvent) {
        if (uiState.saveCompletedEvent > 0) {
            showFormDialog = false
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (uiState.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Catatan Uang Masuk & Keluar",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = {
                    viewModel.clearDialogError()
                    editingCatatan = null
                    showFormDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Catat Uang Masuk / Keluar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard(
                    title = "Uang Masuk",
                    value = Formatters.formatRupiah(uiState.meta.totalPemasukan),
                    icon = Icons.Default.ArrowDownward,
                    accentColor = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Uang Keluar",
                    value = Formatters.formatRupiah(uiState.meta.totalPengeluaran),
                    icon = Icons.Default.ArrowUpward,
                    accentColor = RoseError,
                    modifier = Modifier.weight(1f)
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Sisa Uang (Saldo)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                    Text(
                        text = Formatters.formatRupiah(uiState.meta.saldoBersih),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            SearchBarField(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = "Cari catatan (contoh: listrik, kulakan)..."
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    null to "Semua",
                    "pemasukan" to "Uang Masuk",
                    "pengeluaran" to "Uang Keluar"
                ).forEach { (value, label) ->
                    FilterChip(
                        selected = uiState.selectedJenis == value,
                        onClick = { viewModel.onSelectJenis(value) },
                        label = { Text(label) }
                    )
                }
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                ErrorBanner(message = uiState.errorMessage, onDismiss = viewModel::clearMessages)
            }
        }

        if (uiState.records.isEmpty() && !uiState.isLoading) {
            EmptyStateBox(
                title = "Belum ada catatan uang",
                subtitle = "Ketuk tombol 'Catat Uang Masuk / Keluar' di atas untuk mencatat pemasukan atau biaya toko"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.records, key = { it.idCatatan }) { item ->
                    val isIncome = item.jenis == "pemasukan"
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.keterangan, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${Formatters.formatDateTime(item.tanggal)} • ${if (isIncome) "Uang Masuk" else "Uang Keluar"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (!item.kodeTransaksi.isNullOrBlank()) {
                                        Text(
                                            text = "Dari nota: ${item.kodeTransaksi}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = "${if (isIncome) "+" else "-"} ${Formatters.formatRupiah(item.jumlah)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isIncome) SuccessGreen else RoseError
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ActionChipButton(
                                    text = "Ubah",
                                    icon = Icons.Default.Edit,
                                    onClick = {
                                        viewModel.clearDialogError()
                                        editingCatatan = item
                                        showFormDialog = true
                                    },
                                    tint = TealSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                ActionChipButton(
                                    text = "Hapus",
                                    icon = Icons.Default.Delete,
                                    onClick = { deleteTarget = item },
                                    tint = RoseError,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        KeuanganFormDialog(
            initial = editingCatatan,
            isSaving = uiState.isSaving,
            errorMessage = uiState.dialogError,
            onClearError = viewModel::clearDialogError,
            onSave = { jenis, jumlah, ket, tgl ->
                viewModel.saveCatatan(editingCatatan?.idCatatan, jenis, jumlah, ket, tgl)
            },
            onDismiss = {
                viewModel.clearDialogError()
                showFormDialog = false
            }
        )
    }

    deleteTarget?.let { note ->
        ConfirmDeleteDialog(
            title = "Hapus Catatan Uang",
            message = "Apakah Anda yakin ingin menghapus catatan \"${note.keterangan}\"?",
            onConfirm = {
                viewModel.deleteCatatan(note.idCatatan)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun KeuanganFormDialog(
    initial: CatatanKeuanganDto?,
    isSaving: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var jenis by remember { mutableStateOf(initial?.jenis ?: "pengeluaran") }
    var jumlah by remember {
        mutableStateOf(
            initial?.jumlah?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var keterangan by remember { mutableStateOf(initial?.keterangan ?: "") }
    var tanggal by remember { mutableStateOf(initial?.tanggal ?: Formatters.todayIsoDate()) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(
                if (initial == null) "Catat Uang Baru" else "Ubah Catatan Uang",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!errorMessage.isNullOrBlank()) {
                    ErrorBanner(message = errorMessage, onDismiss = onClearError)
                }
                Text("Pilih Jenis Catatan:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = jenis == "pemasukan",
                        onClick = { jenis = "pemasukan" },
                        label = { Text("Uang Masuk") }
                    )
                    FilterChip(
                        selected = jenis == "pengeluaran",
                        onClick = { jenis = "pengeluaran" },
                        label = { Text("Uang Keluar") }
                    )
                }
                OutlinedTextField(
                    value = jumlah,
                    onValueChange = { jumlah = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Jumlah Uang (Rp) *") },
                    placeholder = { Text("Contoh: 50000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = keterangan,
                    onValueChange = { keterangan = it },
                    label = { Text("Untuk Keperluan Apa? *") },
                    placeholder = { Text("Contoh: Beli gas / Bayar listrik") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(jenis, jumlah, keterangan, tanggal) },
                enabled = !isSaving,
                modifier = Modifier.height(46.dp)
            ) {
                Text(if (isSaving) "Menyimpan..." else "Simpan Catatan")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isSaving,
                modifier = Modifier.height(46.dp)
            ) {
                Text("Batal")
            }
        }
    )
}
