package com.fana06.fanapos.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.fana06.fanapos.data.local.LocalFileStorage
import com.fana06.fanapos.data.model.KategoriDto
import com.fana06.fanapos.data.model.ProdukDto
import com.fana06.fanapos.ui.components.ActionChipButton
import com.fana06.fanapos.ui.components.ConfirmDeleteDialog
import com.fana06.fanapos.ui.components.EmptyStateBox
import com.fana06.fanapos.ui.components.ErrorBanner
import com.fana06.fanapos.ui.components.SearchBarField
import com.fana06.fanapos.ui.theme.AmberAccent
import com.fana06.fanapos.ui.theme.AmberContainer
import com.fana06.fanapos.ui.theme.RoseContainer
import com.fana06.fanapos.ui.theme.RoseError
import com.fana06.fanapos.ui.theme.TealSecondary
import com.fana06.fanapos.ui.viewmodel.ProdukKategoriUiState
import com.fana06.fanapos.ui.viewmodel.ProdukKategoriViewModel
import com.fana06.fanapos.utils.Formatters
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukKategoriScreen(
    uiState: ProdukKategoriUiState,
    viewModel: ProdukKategoriViewModel,
    isOwner: Boolean = true
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showProdukDialog by remember { mutableStateOf(false) }
    var showNeedCategoryAlert by remember { mutableStateOf(false) }
    var editingProduk by remember { mutableStateOf<ProdukDto?>(null) }
    var stokDialogProduk by remember { mutableStateOf<ProdukDto?>(null) }
    var deleteProdukTarget by remember { mutableStateOf<ProdukDto?>(null) }

    var showKategoriDialog by remember { mutableStateOf(false) }
    var editingKategori by remember { mutableStateOf<KategoriDto?>(null) }
    var deleteKategoriTarget by remember { mutableStateOf<KategoriDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.refreshAll()
    }

    LaunchedEffect(uiState.saveCompletedEvent) {
        if (uiState.saveCompletedEvent > 0) {
            showProdukDialog = false
            showKategoriDialog = false
            stokDialogProduk = null
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Barang Dijual", style = MaterialTheme.typography.titleSmall) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Kelompok (Kategori)", style = MaterialTheme.typography.titleSmall) }
            )
        }

        if (uiState.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isOwner) {
                Button(
                    onClick = {
                        viewModel.clearDialogError()
                        if (selectedTab == 0) {
                            if (uiState.kategoriList.isEmpty()) {
                                showNeedCategoryAlert = true
                            } else {
                                editingProduk = null
                                showProdukDialog = true
                            }
                        } else {
                            editingKategori = null
                            showKategoriDialog = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedTab == 0) "Tambah Barang Baru" else "Tambah Kelompok Barang",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            SearchBarField(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = if (selectedTab == 0) "Cari nama atau kode barang..." else "Cari nama kelompok barang..."
            )

            if (!uiState.errorMessage.isNullOrBlank()) {
                ErrorBanner(message = uiState.errorMessage, onDismiss = viewModel::clearMessages)
            }
        }

        if (selectedTab == 0) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedKategoriFilter == null && !uiState.lowStockOnly,
                        onClick = {
                            viewModel.onToggleLowStock(false)
                            viewModel.onSelectKategoriFilter(null)
                        },
                        label = { Text("Semua") }
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.lowStockOnly,
                        onClick = { viewModel.onToggleLowStock(!uiState.lowStockOnly) },
                        label = { Text("Hampir Habis") }
                    )
                }
                items(uiState.kategoriList, key = { it.idKategori }) { kat ->
                    FilterChip(
                        selected = uiState.selectedKategoriFilter == kat.idKategori,
                        onClick = {
                            val next = if (uiState.selectedKategoriFilter == kat.idKategori) null else kat.idKategori
                            viewModel.onSelectKategoriFilter(next)
                        },
                        label = { Text(kat.namaKategori) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.produkList.isEmpty() && !uiState.isLoading) {
                EmptyStateBox(
                    title = "Belum ada barang",
                    subtitle = if (isOwner) {
                        "Ketuk tombol 'Tambah Barang Baru' di atas untuk memasukkan barang yang Anda jual"
                    } else {
                        "Belum ada daftar barang dari Pemilik UMKM"
                    }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.produkList, key = { it.idProduk }) { produk ->
                        ProdukItemCard(
                            produk = produk,
                            isOwner = isOwner,
                            onAdjustStock = {
                                viewModel.clearDialogError()
                                stokDialogProduk = produk
                            },
                            onEdit = {
                                viewModel.clearDialogError()
                                editingProduk = produk
                                showProdukDialog = true
                            },
                            onDelete = { deleteProdukTarget = produk }
                        )
                    }
                }
            }
        } else {
            if (uiState.kategoriList.isEmpty() && !uiState.isLoading) {
                EmptyStateBox(
                    title = "Belum ada kelompok barang",
                    subtitle = if (isOwner) {
                        "Ketuk tombol 'Tambah Kelompok Barang' di atas (contoh: Makanan, Minuman, Sembako)"
                    } else {
                        "Belum ada kelompok barang"
                    }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.kategoriList, key = { it.idKategori }) { kategori ->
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Category,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = kategori.namaKategori,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (!kategori.deskripsi.isNullOrBlank()) {
                                            Text(
                                                text = kategori.deskripsi,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "${kategori.jumlahProduk} barang di kelompok ini",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                if (isOwner) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ActionChipButton(
                                            text = "Ubah",
                                            icon = Icons.Default.Edit,
                                            onClick = {
                                                viewModel.clearDialogError()
                                                editingKategori = kategori
                                                showKategoriDialog = true
                                            },
                                            tint = TealSecondary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        ActionChipButton(
                                            text = "Hapus",
                                            icon = Icons.Default.Delete,
                                            onClick = { deleteKategoriTarget = kategori },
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

    if (showNeedCategoryAlert) {
        AlertDialog(
            onDismissRequest = { showNeedCategoryAlert = false },
            title = { Text("Buat Kelompok Barang Dulu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Sebelum menambahkan barang, buat dulu kelompoknya (contoh: Makanan, Minuman, Sembako).",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(onClick = {
                    showNeedCategoryAlert = false
                    selectedTab = 1
                    editingKategori = null
                    viewModel.clearDialogError()
                    showKategoriDialog = true
                }) {
                    Text("Buat Kelompok Sekarang")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNeedCategoryAlert = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    if (showKategoriDialog) {
        KategoriFormDialog(
            initial = editingKategori,
            isSaving = uiState.isSaving,
            errorMessage = uiState.dialogError,
            onClearError = viewModel::clearDialogError,
            onSave = { nama, deskripsi ->
                viewModel.saveKategori(editingKategori?.idKategori, nama, deskripsi)
            },
            onDismiss = {
                viewModel.clearDialogError()
                showKategoriDialog = false
            }
        )
    }

    if (showProdukDialog) {
        ProdukFormDialog(
            initial = editingProduk,
            kategoriList = uiState.kategoriList,
            isSaving = uiState.isSaving,
            errorMessage = uiState.dialogError,
            onClearError = viewModel::clearDialogError,
            onSave = { idKat, kode, nama, harga, stok, satuan, gambarPath ->
                viewModel.saveProduk(
                    editingId = editingProduk?.idProduk,
                    idKategori = idKat,
                    kodeProduk = kode,
                    namaProduk = nama,
                    hargaText = harga,
                    stokText = stok,
                    satuan = satuan,
                    gambarPath = gambarPath
                )
            },
            onDismiss = {
                viewModel.clearDialogError()
                showProdukDialog = false
            }
        )
    }

    stokDialogProduk?.let { produk ->
        StokAdjustDialog(
            produk = produk,
            isSaving = uiState.isSaving,
            errorMessage = uiState.dialogError,
            onClearError = viewModel::clearDialogError,
            onSave = { stokText ->
                viewModel.adjustStok(produk.idProduk, stokText)
            },
            onDismiss = {
                viewModel.clearDialogError()
                stokDialogProduk = null
            }
        )
    }

    deleteProdukTarget?.let { produk ->
        ConfirmDeleteDialog(
            title = "Hapus Barang",
            message = "Apakah Anda yakin ingin menghapus barang \"${produk.namaProduk}\"?",
            onConfirm = {
                viewModel.deleteProduk(produk.idProduk)
                deleteProdukTarget = null
            },
            onDismiss = { deleteProdukTarget = null }
        )
    }

    deleteKategoriTarget?.let { kat ->
        ConfirmDeleteDialog(
            title = "Hapus Kelompok Barang",
            message = "Apakah Anda yakin ingin menghapus kelompok \"${kat.namaKategori}\"?",
            onConfirm = {
                viewModel.deleteKategori(kat.idKategori)
                deleteKategoriTarget = null
            },
            onDismiss = { deleteKategoriTarget = null }
        )
    }
}

@Composable
private fun ProdukItemCard(
    produk: ProdukDto,
    isOwner: Boolean,
    onAdjustStock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val imageFile = remember(produk.gambarPath) {
        produk.gambarPath?.let { File(it) }?.takeIf { it.exists() }
    }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageFile != null) {
                        AsyncImage(
                            model = imageFile,
                            contentDescription = produk.namaProduk,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            Icons.Default.Inventory,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(produk.namaProduk, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${produk.namaKategori} • Kode: ${produk.kodeProduk}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = Formatters.formatRupiah(produk.harga),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = when {
                            produk.stok <= 0 -> RoseContainer
                            produk.stok <= 5 -> AmberContainer
                            else -> MaterialTheme.colorScheme.primaryContainer
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = when {
                                produk.stok <= 0 -> "Stok Habis (0 ${produk.satuan})"
                                produk.stok <= 5 -> "Hampir Habis: ${produk.stok} ${produk.satuan}"
                                else -> "Stok Tersedia: ${produk.stok} ${produk.satuan}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                produk.stok <= 0 -> RoseError
                                produk.stok <= 5 -> AmberAccent
                                else -> MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (isOwner) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionChipButton(
                        text = "Atur Stok",
                        icon = Icons.Default.Inventory,
                        onClick = onAdjustStock,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    ActionChipButton(
                        text = "Ubah",
                        icon = Icons.Default.Edit,
                        onClick = onEdit,
                        tint = TealSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    ActionChipButton(
                        text = "Hapus",
                        icon = Icons.Default.Delete,
                        onClick = onDelete,
                        tint = RoseError,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun KategoriFormDialog(
    initial: KategoriDto?,
    isSaving: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onSave: (String, String?) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by remember { mutableStateOf(initial?.namaKategori ?: "") }
    var deskripsi by remember { mutableStateOf(initial?.deskripsi ?: "") }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(
                if (initial == null) "Tambah Kelompok Barang" else "Ubah Kelompok Barang",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!errorMessage.isNullOrBlank()) {
                    ErrorBanner(message = errorMessage, onDismiss = onClearError)
                }
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Kelompok * (contoh: Minuman)") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Catatan Singkat (Boleh Kosong)") },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nama, deskripsi) },
                enabled = !isSaving,
                modifier = Modifier.height(46.dp)
            ) {
                Text(if (isSaving) "Menyimpan..." else "Simpan")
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProdukFormDialog(
    initial: ProdukDto?,
    kategoriList: List<KategoriDto>,
    isSaving: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onSave: (Int?, String, String, String, String, String, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var expandedKategori by remember { mutableStateOf(false) }
    var selectedKategoriId by remember {
        mutableStateOf(initial?.idKategori ?: kategoriList.firstOrNull()?.idKategori)
    }
    var kode by remember { mutableStateOf(initial?.kodeProduk ?: "") }
    var nama by remember { mutableStateOf(initial?.namaProduk ?: "") }
    var harga by remember {
        mutableStateOf(
            initial?.harga?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var stok by remember { mutableStateOf(initial?.stok?.toString() ?: "0") }
    var satuan by remember { mutableStateOf(initial?.satuan ?: "pcs") }
    var gambarPath by remember { mutableStateOf(initial?.gambarPath ?: "") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            LocalFileStorage.saveProductImage(context, uri)
                .onSuccess { path ->
                    gambarPath = path
                    Toast.makeText(context, "Foto barang berhasil disimpan", Toast.LENGTH_SHORT).show()
                }
                .onFailure { err ->
                    Toast.makeText(context, err.localizedMessage ?: "Gagal menyimpan foto", Toast.LENGTH_SHORT).show()
                }
        }
    }

    val selectedKategoriName = kategoriList.firstOrNull { it.idKategori == selectedKategoriId }?.namaKategori
        ?: "Pilih Kelompok"

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(
                if (initial == null) "Tambah Barang Baru" else "Ubah Data Barang",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!errorMessage.isNullOrBlank()) {
                    ErrorBanner(message = errorMessage, onDismiss = onClearError)
                }

                ExposedDropdownMenuBox(
                    expanded = expandedKategori,
                    onExpandedChange = { expandedKategori = !expandedKategori }
                ) {
                    OutlinedTextField(
                        value = selectedKategoriName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kelompok Barang *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedKategori) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedKategori,
                        onDismissRequest = { expandedKategori = false }
                    ) {
                        kategoriList.forEach { kat ->
                            DropdownMenuItem(
                                text = { Text(kat.namaKategori, style = MaterialTheme.typography.bodyLarge) },
                                onClick = {
                                    selectedKategoriId = kat.idKategori
                                    expandedKategori = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = kode,
                    onValueChange = { kode = it },
                    label = { Text("Kode Barang * (contoh: BRG-01)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Barang *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = harga,
                        onValueChange = { harga = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Harga Jual *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stok,
                        onValueChange = { stok = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Jumlah Stok *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = satuan,
                    onValueChange = { satuan = it },
                    label = { Text("Satuan * (contoh: pcs, bungkus, kg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { imagePicker.launch("image/*") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (gambarPath.isBlank()) "Pilih Foto Barang (Opsional)" else "Ganti Foto Barang")
                }
                if (gambarPath.isNotBlank()) {
                    Text(
                        text = "Foto tersimpan: ${File(gambarPath).name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedKategoriId, kode, nama, harga, stok, satuan, gambarPath) },
                enabled = !isSaving,
                modifier = Modifier.height(46.dp)
            ) {
                Text(if (isSaving) "Menyimpan..." else "Simpan Barang")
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

@Composable
private fun StokAdjustDialog(
    produk: ProdukDto,
    isSaving: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var stokText by remember { mutableStateOf(produk.stok.toString()) }
    val currentVal = stokText.toIntOrNull() ?: 0

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text("Atur Stok: ${produk.namaProduk}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!errorMessage.isNullOrBlank()) {
                    ErrorBanner(message = errorMessage, onDismiss = onClearError)
                }
                Text("Stok sekarang: ${produk.stok} ${produk.satuan}", style = MaterialTheme.typography.bodyLarge)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (currentVal > 0) stokText = (currentVal - 1).toString() },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("- 1", style = MaterialTheme.typography.titleSmall)
                    }
                    OutlinedTextField(
                        value = stokText,
                        onValueChange = { stokText = it.filter { ch -> ch.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { stokText = (currentVal + 1).toString() },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("+ 1", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(stokText) },
                enabled = !isSaving,
                modifier = Modifier.height(46.dp)
            ) {
                Text(if (isSaving) "Menyimpan..." else "Simpan Stok")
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
