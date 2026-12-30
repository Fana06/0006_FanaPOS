package com.fana06.fanapos.view

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataKategori
import com.fana06.fanapos.modeldata.DetailKategori
import com.fana06.fanapos.modeldata.toDetailKategori
import com.fana06.fanapos.ui.theme.FanaTheme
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
    val spacing = FanaTheme.spacing
    val semantic = FanaTheme.colors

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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiKategori.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        bottomBar = {
            if (isOwner) {
                val addInteraction = remember { MutableInteractionSource() }
                ThumbZoneBottomBar {
                    Button(
                        onClick = {
                            editingId = null
                            viewModel.clearPesan()
                            viewModel.updateUiState(DetailKategori())
                            showFormDialog = true
                        },
                        interactionSource = addInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = spacing.primaryButtonHeight)
                            .pressScale(addInteraction),
                        shape = RoundedCornerShape(spacing.pillRadius)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(spacing.xs))
                        Text(
                            "Tambah Kelompok",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                    }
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
                modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                SearchBarField(
                    query = viewModel.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = "Cari nama kelompok barang..."
                )
                AnimatedVisibility(visible = viewModel.pesanError != null && !showFormDialog) {
                    viewModel.pesanError?.let {
                        ErrorBanner(message = it, onDismiss = viewModel::clearPesan)
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                FanaStateTransition(targetState = viewModel.statusUiKategori) { status ->
                    when (status) {
                        is StatusUiKategori.Loading -> LoadingScreen(
                            message = "Sedang memuat daftar kelompok barang..."
                        )
                        is StatusUiKategori.Error -> ErrorScreen(
                            pesan = status.pesan,
                            retryAction = viewModel::loadKategori,
                            actionHint = "Periksa koneksi ke server toko, lalu ketuk Coba Lagi."
                        )
                        is StatusUiKategori.Success -> {
                            if (status.daftarKategori.isEmpty()) {
                                val isFiltered = viewModel.searchQuery.isNotBlank()
                                EmptyStateBox(
                                    title = if (isFiltered) "Kelompok tidak ditemukan" else "Belum ada kelompok barang",
                                    subtitle = when {
                                        isFiltered -> "Ubah kata pencarian atau hapus pencarian untuk melihat semua kelompok."
                                        isOwner -> "Ketuk tombol 'Tambah Kelompok' di bawah (contoh: Makanan, Minuman)."
                                        else -> "Minta pemilik toko menambahkan kelompok barang terlebih dahulu."
                                    },
                                    modifier = Modifier.padding(horizontal = spacing.md)
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.xs),
                                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                                ) {
                                    items(status.daftarKategori, key = { it.idKategori }) { kat ->
                                        Card(
                                            shape = RoundedCornerShape(spacing.cardRadius),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, semantic.outlineSubtle),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(spacing.md),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .background(
                                                            MaterialTheme.colorScheme.primaryContainer,
                                                            RoundedCornerShape(12.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        Icons.Default.Category,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(spacing.sm))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        kat.namaKategori,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (!kat.deskripsi.isNullOrBlank()) {
                                                        Text(
                                                            kat.deskripsi,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    StatusBadge(
                                                        text = "${kat.jumlahProduk} barang",
                                                        tone = if (kat.jumlahProduk > 0) StatusTone.INFO else StatusTone.NEUTRAL
                                                    )
                                                }
                                                if (isOwner) {
                                                    Spacer(modifier = Modifier.width(spacing.xs))
                                                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                                        Surface(
                                                            onClick = {
                                                                editingId = kat.idKategori
                                                                viewModel.clearPesan()
                                                                viewModel.updateUiState(kat.toDetailKategori())
                                                                showFormDialog = true
                                                            },
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = semantic.infoContainer,
                                                            modifier = Modifier.size(spacing.minTouchTarget)
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    Icons.Default.Edit,
                                                                    contentDescription = "Ubah ${kat.namaKategori}",
                                                                    tint = semantic.info,
                                                                    modifier = Modifier.size(20.dp)
                                                                )
                                                            }
                                                        }
                                                        Surface(
                                                            onClick = { deleteTarget = kat },
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = semantic.dangerContainer,
                                                            modifier = Modifier.size(spacing.minTouchTarget)
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    Icons.Default.Delete,
                                                                    contentDescription = "Hapus ${kat.namaKategori}",
                                                                    tint = semantic.danger,
                                                                    modifier = Modifier.size(20.dp)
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
                }
            }
        }
    }

    if (showFormDialog) {
        val detail = viewModel.uiStateKategori.detailKategori
        var touchedNama by remember(editingId, showFormDialog) { mutableStateOf(false) }
        val namaErr = touchedNama && detail.namaKategori.trim().isEmpty()

        AlertDialog(
            onDismissRequest = { if (!viewModel.isSaving) showFormDialog = false },
            title = {
                Text(
                    if (editingId == null) "Tambah Kelompok Barang" else "Ubah Kelompok Barang",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    AnimatedVisibility(visible = viewModel.pesanError != null) {
                        viewModel.pesanError?.let {
                            ErrorBanner(message = it, onDismiss = viewModel::clearPesan)
                        }
                    }
                    OutlinedTextField(
                        value = detail.namaKategori,
                        onValueChange = {
                            touchedNama = true
                            viewModel.updateUiState(detail.copy(namaKategori = it))
                        },
                        label = { Text("Nama Kelompok *") },
                        isError = namaErr,
                        supportingText = if (namaErr) { { Text("Nama kelompok wajib diisi sebelum menyimpan.") } } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(spacing.pillRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = detail.deskripsi,
                        onValueChange = { viewModel.updateUiState(detail.copy(deskripsi = it)) },
                        label = { Text("Catatan Singkat (Opsional)") },
                        shape = RoundedCornerShape(spacing.pillRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        touchedNama = true
                        coroutineScope.launch {
                            if (viewModel.simpanKategori(editingId)) {
                                showFormDialog = false
                            }
                        }
                    },
                    enabled = !viewModel.isSaving,
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                ) {
                    Text(if (viewModel.isSaving) "Menyimpan..." else stringResource(R.string.btn_simpan))
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showFormDialog = false },
                    enabled = !viewModel.isSaving,
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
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
