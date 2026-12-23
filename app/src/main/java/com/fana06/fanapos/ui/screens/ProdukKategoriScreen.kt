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
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import com.fana06.fanapos.ui.components.ConfirmDeleteDialog
import com.fana06.fanapos.ui.components.EmptyStateBox
import com.fana06.fanapos.ui.components.ErrorBanner
import com.fana06.fanapos.ui.components.SearchBarField
import com.fana06.fanapos.ui.theme.AmberAccent
import com.fana06.fanapos.ui.theme.AmberContainer
import com.fana06.fanapos.ui.viewmodel.ProdukKategoriUiState
import com.fana06.fanapos.ui.viewmodel.ProdukKategoriViewModel
import com.fana06.fanapos.utils.Formatters
import java.io.File

@Composable
fun ProdukKategoriScreen(
    uiState: ProdukKategoriUiState,
    viewModel: ProdukKategoriViewModel
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showProdukDialog by remember { mutableStateOf(false) }
    var editingProduk by remember { mutableStateOf<ProdukDto?>(null) }
    var stokDialogProduk by remember { mutableStateOf<ProdukDto?>(null) }
    var deleteProdukTarget by remember { mutableStateOf<ProdukDto?>(null) }

    var showKategoriDialog by remember { mutableStateOf(false) }
    var editingKategori by remember { mutableStateOf<KategoriDto?>(null) }
    var deleteKategoriTarget by remember { mutableStateOf<KategoriDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.refreshAll()
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        editingProduk = null
                        showProdukDialog = true
                    } else {
                        editingKategori = null
                        showKategoriDialog = true
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Produk & Stok") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Kategori") }
                )
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                SearchBarField(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = if (selectedTab == 0) "Cari nama atau kode produk..." else "Cari nama kategori..."
                )

                if (!uiState.errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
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
                            label = { Text("Stok Menipis") }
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
                        title = "Belum ada produk",
                        subtitle = "Pastikan sudah membuat kategori lalu tekan + untuk menambah produk"
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.produkList, key = { it.idProduk }) { produk ->
                            ProdukItemCard(
                                produk = produk,
                                onAdjustStock = { stokDialogProduk = produk },
                                onEdit = {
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
                        title = "Belum ada kategori",
                        subtitle = "Tekan + untuk menambahkan kategori produk pertama Anda"
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.kategoriList, key = { it.idKategori }) { kategori ->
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
                                    Icon(
                                        Icons.Default.Category,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(kategori.namaKategori, fontWeight = FontWeight.SemiBold)
                                        if (!kategori.deskripsi.isNullOrBlank()) {
                                            Text(
                                                text = kategori.deskripsi,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "${kategori.jumlahProduk} produk",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingKategori = kategori
                                        showKategoriDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah")
                                    }
                                    IconButton(onClick = { deleteKategoriTarget = kategori }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            tint = MaterialTheme.colorScheme.error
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

    if (showKategoriDialog) {
        KategoriFormDialog(
            initial = editingKategori,
            onSave = { nama, deskripsi ->
                viewModel.saveKategori(editingKategori?.idKategori, nama, deskripsi)
                showKategoriDialog = false
            },
            onDismiss = { showKategoriDialog = false }
        )
    }

    if (showProdukDialog) {
        ProdukFormDialog(
            initial = editingProduk,
            kategoriList = uiState.kategoriList,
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
                showProdukDialog = false
            },
            onDismiss = { showProdukDialog = false }
        )
    }

    stokDialogProduk?.let { produk ->
        StokAdjustDialog(
            produk = produk,
            onSave = { newStok ->
                viewModel.adjustStok(produk.idProduk, newStok)
                stokDialogProduk = null
            },
            onDismiss = { stokDialogProduk = null }
        )
    }

    deleteProdukTarget?.let { produk ->
        ConfirmDeleteDialog(
            title = "Hapus Produk",
            message = "Apakah Anda yakin ingin menghapus produk \"${produk.namaProduk}\"?",
            onConfirm = {
                viewModel.deleteProduk(produk.idProduk)
                deleteProdukTarget = null
            },
            onDismiss = { deleteProdukTarget = null }
        )
    }

    deleteKategoriTarget?.let { kat ->
        ConfirmDeleteDialog(
            title = "Hapus Kategori",
            message = "Apakah Anda yakin ingin menghapus kategori \"${kat.namaKategori}\"?",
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
    onAdjustStock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val imageFile = remember(produk.gambarPath) {
        produk.gambarPath?.let { File(it) }?.takeIf { it.exists() }
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(10.dp))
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
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(produk.namaProduk, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${produk.kodeProduk} • ${produk.namaKategori}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = Formatters.formatRupiah(produk.harga),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = if (produk.stok <= 5) AmberContainer else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Stok: ${produk.stok} ${produk.satuan}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (produk.stok <= 5) AmberAccent else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = onAdjustStock, contentPadding = PaddingValues(horizontal = 6.dp)) {
                    Text("Stok")
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Ubah", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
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

@Composable
private fun KategoriFormDialog(
    initial: KategoriDto?,
    onSave: (String, String?) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by remember { mutableStateOf(initial?.namaKategori ?: "") }
    var deskripsi by remember { mutableStateOf(initial?.deskripsi ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Kategori" else "Ubah Kategori") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Kategori *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi (Opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(nama, deskripsi) }) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProdukFormDialog(
    initial: ProdukDto?,
    kategoriList: List<KategoriDto>,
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
    var harga by remember { mutableStateOf(initial?.harga?.toLong()?.toString() ?: "") }
    var stok by remember { mutableStateOf(initial?.stok?.toString() ?: "0") }
    var satuan by remember { mutableStateOf(initial?.satuan ?: "pcs") }
    var gambarPath by remember { mutableStateOf(initial?.gambarPath ?: "") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            LocalFileStorage.saveProductImage(context, uri)
                .onSuccess { path ->
                    gambarPath = path
                    Toast.makeText(context, "Gambar disimpan ke penyimpanan lokal", Toast.LENGTH_SHORT).show()
                }
                .onFailure { err ->
                    Toast.makeText(context, err.localizedMessage ?: "Gagal menyimpan gambar", Toast.LENGTH_SHORT).show()
                }
        }
    }

    val selectedKategoriName = kategoriList.firstOrNull { it.idKategori == selectedKategoriId }?.namaKategori
        ?: "Pilih Kategori"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Produk" else "Ubah Produk") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = expandedKategori,
                    onExpandedChange = { expandedKategori = !expandedKategori }
                ) {
                    OutlinedTextField(
                        value = selectedKategoriName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedKategori) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedKategori,
                        onDismissRequest = { expandedKategori = false }
                    ) {
                        kategoriList.forEach { kat ->
                            DropdownMenuItem(
                                text = { Text(kat.namaKategori) },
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
                    label = { Text("Kode Produk *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Produk *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = harga,
                        onValueChange = { harga = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Harga *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stok,
                        onValueChange = { stok = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Stok *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = satuan,
                    onValueChange = { satuan = it },
                    label = { Text("Satuan * (pcs, cup, kg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { imagePicker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (gambarPath.isBlank()) "Pilih Gambar Produk (Lokal)" else "Ganti Gambar Lokal")
                }
                if (gambarPath.isNotBlank()) {
                    Text(
                        text = "Path lokal: ${File(gambarPath).name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(selectedKategoriId, kode, nama, harga, stok, satuan, gambarPath)
            }) {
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

@Composable
private fun StokAdjustDialog(
    produk: ProdukDto,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var stokText by remember { mutableStateOf(produk.stok.toString()) }
    val currentVal = stokText.toIntOrNull() ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur Stok: ${produk.namaProduk}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Stok saat ini: ${produk.stok} ${produk.satuan}")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = {
                        if (currentVal > 0) stokText = (currentVal - 1).toString()
                    }) {
                        Text("-1")
                    }
                    OutlinedTextField(
                        value = stokText,
                        onValueChange = { stokText = it.filter { ch -> ch.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = {
                        stokText = (currentVal + 1).toString()
                    }) {
                        Text("+1")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(stokText.toIntOrNull() ?: 0) }) {
                Text("Perbarui")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
