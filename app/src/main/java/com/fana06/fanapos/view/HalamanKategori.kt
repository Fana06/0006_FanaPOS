package com.fana06.fanapos.view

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataKategori
import com.fana06.fanapos.modeldata.DetailKategori
import com.fana06.fanapos.modeldata.toDetailKategori
import com.fana06.fanapos.ui.theme.RoseError
import com.fana06.fanapos.ui.theme.TealSecondary
import com.fana06.fanapos.view.route.DestinasiKategori
import com.fana06.fanapos.viewmodel.KategoriViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.StatusUiKategori
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanKategori(
    isOwner: Boolean,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KategoriViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showFormDialog by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<Int?>(null) }
    var deleteTarget by remember { mutableStateOf<DataKategori?>(null) }

    LaunchedEffect(viewModel.pesanSukses) {
        viewModel.pesanSukses?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearPesan()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiKategori.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            if (isOwner) {
                FloatingActionButton(
                    onClick = {
                        editingId = null
                        viewModel.clearPesan()
                        viewModel.updateUiState(DetailKategori())
                        showFormDialog = true
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Kelompok")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchBarField(
                    query = viewModel.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = "Cari nama kelompok barang..."
                )
                viewModel.pesanError?.let {
                    if (!showFormDialog) {
                        ErrorBanner(message = it, onDismiss = viewModel::clearPesan)
                    }
                }
            }

            when (val status = viewModel.statusUiKategori) {
                is StatusUiKategori.Loading -> LoadingScreen()
                is StatusUiKategori.Error -> ErrorScreen(pesan = status.pesan, retryAction = viewModel::loadKategori)
                is StatusUiKategori.Success -> {
                    if (status.daftarKategori.isEmpty()) {
                        EmptyStateBox(
                            title = "Belum ada kelompok barang",
                            subtitle = if (isOwner) "Ketuk tombol + di kanan bawah (contoh: Makanan, Minuman)" else "Belum ada kategori",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(status.daftarKategori, key = { it.idKategori }) { kat ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Category, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(kat.namaKategori, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                if (!kat.deskripsi.isNullOrBlank()) {
                                                    Text(kat.deskripsi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Text("${kat.jumlahProduk} barang", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                        if (isOwner) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                ActionChipButton(
                                                    text = stringResource(R.string.btn_ubah),
                                                    icon = Icons.Default.Edit,
                                                    onClick = {
                                                        editingId = kat.idKategori
                                                        viewModel.clearPesan()
                                                        viewModel.updateUiState(kat.toDetailKategori())
                                                        showFormDialog = true
                                                    },
                                                    tint = TealSecondary,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                ActionChipButton(
                                                    text = stringResource(R.string.btn_hapus),
                                                    icon = Icons.Default.Delete,
                                                    onClick = { deleteTarget = kat },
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
                }
            }
        }
    }

    if (showFormDialog) {
        val detail = viewModel.uiStateKategori.detailKategori
        AlertDialog(
            onDismissRequest = { if (!viewModel.isSaving) showFormDialog = false },
            title = {
                Text(
                    if (editingId == null) "Tambah Kelompok Barang" else "Ubah Kelompok Barang",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    viewModel.pesanError?.let {
                        ErrorBanner(message = it, onDismiss = viewModel::clearPesan)
                    }
                    OutlinedTextField(
                        value = detail.namaKategori,
                        onValueChange = { viewModel.updateUiState(detail.copy(namaKategori = it)) },
                        label = { Text("Nama Kelompok *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = detail.deskripsi,
                        onValueChange = { viewModel.updateUiState(detail.copy(deskripsi = it)) },
                        label = { Text("Catatan Singkat (Opsional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            if (viewModel.simpanKategori(editingId)) {
                                showFormDialog = false
                            }
                        }
                    },
                    enabled = !viewModel.isSaving,
                    modifier = Modifier.height(46.dp)
                ) {
                    Text(if (viewModel.isSaving) "Menyimpan..." else stringResource(R.string.btn_simpan))
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showFormDialog = false },
                    enabled = !viewModel.isSaving,
                    modifier = Modifier.height(46.dp)
                ) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }

    deleteTarget?.let { kat ->
        ConfirmDeleteDialog(
            message = "Apakah Anda yakin ingin menghapus kelompok \"${kat.namaKategori}\"?",
            onConfirm = {
                viewModel.hapusKategori(kat.idKategori)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}
