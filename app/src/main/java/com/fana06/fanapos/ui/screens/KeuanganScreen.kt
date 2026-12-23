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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.fana06.fanapos.ui.components.ConfirmDeleteDialog
import com.fana06.fanapos.ui.components.EmptyStateBox
import com.fana06.fanapos.ui.components.ErrorBanner
import com.fana06.fanapos.ui.components.MetricCard
import com.fana06.fanapos.ui.components.SearchBarField
import com.fana06.fanapos.ui.theme.RoseError
import com.fana06.fanapos.ui.theme.SuccessGreen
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

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingCatatan = null
                showFormDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Catatan")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Pencatatan Keuangan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricCard(
                        title = "Pemasukan",
                        value = Formatters.formatRupiah(uiState.meta.totalPemasukan),
                        icon = Icons.Default.ArrowDownward,
                        accentColor = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Pengeluaran",
                        value = Formatters.formatRupiah(uiState.meta.totalPengeluaran),
                        icon = Icons.Default.ArrowUpward,
                        accentColor = RoseError,
                        modifier = Modifier.weight(1f)
                    )
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Saldo Bersih", fontWeight = FontWeight.Medium)
                        Text(
                            text = Formatters.formatRupiah(uiState.meta.saldoBersih),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                SearchBarField(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = "Cari keterangan catatan..."
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        null to "Semua",
                        "pemasukan" to "Pemasukan",
                        "pengeluaran" to "Pengeluaran"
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
                    title = "Belum ada catatan keuangan",
                    subtitle = "Tekan tombol + untuk mencatat pemasukan atau pengeluaran"
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.records, key = { it.idCatatan }) { item ->
                        val isIncome = item.jenis == "pemasukan"
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.keterangan, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${Formatters.formatDateTime(item.tanggal)} • ${item.jenis.replaceFirstChar { it.uppercase() }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (!item.kodeTransaksi.isNullOrBlank()) {
                                        Text(
                                            text = "Ref: ${item.kodeTransaksi}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = "${if (isIncome) "+" else "-"} ${Formatters.formatRupiah(item.jumlah)}",
                                    fontWeight = FontWeight.Bold,
                                    color = if (isIncome) SuccessGreen else RoseError
                                )
                                IconButton(
                                    onClick = {
                                        editingCatatan = item
                                        showFormDialog = true
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Ubah", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { deleteTarget = item },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Hapus",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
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
            onSave = { jenis, jumlah, ket, tgl ->
                viewModel.saveCatatan(editingCatatan?.idCatatan, jenis, jumlah, ket, tgl)
                showFormDialog = false
            },
            onDismiss = { showFormDialog = false }
        )
    }

    deleteTarget?.let { note ->
        ConfirmDeleteDialog(
            title = "Hapus Catatan Keuangan",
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
    onSave: (String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var jenis by remember { mutableStateOf(initial?.jenis ?: "pengeluaran") }
    var jumlah by remember { mutableStateOf(initial?.jumlah?.toLong()?.toString() ?: "") }
    var keterangan by remember { mutableStateOf(initial?.keterangan ?: "") }
    var tanggal by remember { mutableStateOf(initial?.tanggal ?: Formatters.todayIsoDate()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Catat Keuangan" else "Ubah Catatan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = jenis == "pemasukan",
                        onClick = { jenis = "pemasukan" },
                        label = { Text("Pemasukan") }
                    )
                    FilterChip(
                        selected = jenis == "pengeluaran",
                        onClick = { jenis = "pengeluaran" },
                        label = { Text("Pengeluaran") }
                    )
                }
                OutlinedTextField(
                    value = jumlah,
                    onValueChange = { jumlah = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Nominal (Rp) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = keterangan,
                    onValueChange = { keterangan = it },
                    label = { Text("Keterangan *") },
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
            Button(onClick = { onSave(jenis, jumlah, keterangan, tanggal) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
