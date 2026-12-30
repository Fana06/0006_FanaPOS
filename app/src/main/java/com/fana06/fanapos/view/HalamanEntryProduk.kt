package com.fana06.fanapos.view

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataKategori
import com.fana06.fanapos.modeldata.DetailProduk
import com.fana06.fanapos.modeldata.UiStateProduk
import com.fana06.fanapos.repositori.LocalFileStorage
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.view.route.DestinasiEntryProduk
import com.fana06.fanapos.viewmodel.EntryProdukViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEntryProduk(
    navigateBack: () -> Unit,
    navigateToKategori: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val spacing = FanaTheme.spacing
    val saveInteraction = remember { MutableInteractionSource() }

    LaunchedEffect(Unit) {
        viewModel.loadKategori()
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiEntryProduk.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = {
            ThumbZoneBottomBar {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            if (viewModel.simpanProduk()) {
                                navigateBack()
                            }
                        }
                    },
                    enabled = viewModel.uiStateProduk.isEntryValid && !viewModel.isLoading,
                    interactionSource = saveInteraction,
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = spacing.primaryButtonHeight)
                        .pressScale(saveInteraction)
                ) {
                    Text(
                        text = if (viewModel.isLoading) "Menyimpan..." else stringResource(R.string.btn_simpan),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2
                    )
                }
            }
        }
    ) { innerPadding ->
        EntryProdukBody(
            uiStateProduk = viewModel.uiStateProduk,
            daftarKategori = viewModel.daftarKategori,
            pesanError = viewModel.pesanError,
            onProdukValueChange = viewModel::updateUiState,
            onNavigateToKategori = navigateToKategori,
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

@Composable
fun EntryProdukBody(
    uiStateProduk: UiStateProduk,
    daftarKategori: List<DataKategori>,
    pesanError: String?,
    onProdukValueChange: (DetailProduk) -> Unit,
    onNavigateToKategori: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val spacing = FanaTheme.spacing
    val semantic = FanaTheme.colors

    Column(
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        modifier = modifier.padding(spacing.md)
    ) {
        AnimatedVisibility(visible = !pesanError.isNullOrBlank()) {
            pesanError?.let { ErrorBanner(message = it) }
        }

        if (daftarKategori.isEmpty() && onNavigateToKategori != null) {
            EmptyStateBox(
                title = "Belum ada Kelompok Barang",
                subtitle = "Buat minimal 1 kelompok barang terlebih dahulu sebelum menyimpan produk."
            )
            OutlinedButton(
                onClick = onNavigateToKategori,
                shape = RoundedCornerShape(spacing.pillRadius),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = spacing.minTouchTarget)
            ) {
                Text("Buat Kelompok Barang Sekarang", maxLines = 2)
            }
        }

        Card(
            shape = RoundedCornerShape(spacing.cardRadius),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, semantic.outlineSubtle),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            FormTambahProduk(
                detailProduk = uiStateProduk.detailProduk,
                daftarKategori = daftarKategori,
                onValueChange = onProdukValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md)
            )
        }
    }
}

@Composable
fun FormTambahProduk(
    detailProduk: DetailProduk,
    daftarKategori: List<DataKategori>,
    modifier: Modifier = Modifier,
    onValueChange: (DetailProduk) -> Unit = {},
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val spacing = FanaTheme.spacing
    var touchedKode by remember { mutableStateOf(false) }
    var touchedNama by remember { mutableStateOf(false) }
    var touchedHarga by remember { mutableStateOf(false) }
    var touchedStok by remember { mutableStateOf(false) }
    var touchedSatuan by remember { mutableStateOf(false) }

    val kodeErr = touchedKode && detailProduk.kodeProduk.isBlank()
    val namaErr = touchedNama && detailProduk.namaProduk.isBlank()
    val hargaNum = detailProduk.harga.toDoubleOrNull()
    val hargaErr = touchedHarga && (hargaNum == null || hargaNum < 0)
    val stokNum = detailProduk.stok.toIntOrNull()
    val stokErr = touchedStok && (stokNum == null || stokNum < 0)
    val satuanErr = touchedSatuan && detailProduk.satuan.isBlank()

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            LocalFileStorage.saveProductImage(context, uri)
                .onSuccess { path ->
                    onValueChange(detailProduk.copy(gambarPath = path))
                    Toast.makeText(context, "Foto barang berhasil disimpan", Toast.LENGTH_SHORT).show()
                }
                .onFailure { err ->
                    Toast.makeText(context, err.localizedMessage ?: "Gagal menyimpan foto. Coba pilih gambar lain.", Toast.LENGTH_SHORT).show()
                }
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        Text("Pilih Kelompok Barang *", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            items(daftarKategori, key = { it.idKategori }) { kat ->
                FilterChip(
                    selected = detailProduk.idKategori == kat.idKategori,
                    onClick = { onValueChange(detailProduk.copy(idKategori = kat.idKategori)) },
                    label = { Text(kat.namaKategori) },
                    enabled = enabled,
                    modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                )
            }
        }

        OutlinedTextField(
            value = detailProduk.kodeProduk,
            onValueChange = {
                touchedKode = true
                onValueChange(detailProduk.copy(kodeProduk = it))
            },
            label = { Text("Kode Barang * (contoh: BRG-01)") },
            isError = kodeErr,
            supportingText = if (kodeErr) { { Text("Isi kode barang singkat agar mudah dicari.") } } else null,
            shape = RoundedCornerShape(spacing.pillRadius),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedTextField(
            value = detailProduk.namaProduk,
            onValueChange = {
                touchedNama = true
                onValueChange(detailProduk.copy(namaProduk = it))
            },
            label = { Text("Nama Barang *") },
            isError = namaErr,
            supportingText = if (namaErr) { { Text("Nama barang wajib diisi sebelum disimpan.") } } else null,
            shape = RoundedCornerShape(spacing.pillRadius),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            OutlinedTextField(
                value = detailProduk.harga,
                onValueChange = { raw ->
                    touchedHarga = true
                    onValueChange(detailProduk.copy(harga = raw.filter { it.isDigit() || it == '.' }))
                },
                label = { Text("Harga Jual *") },
                isError = hargaErr,
                supportingText = if (hargaErr) { { Text("Isi angka 0 atau lebih") } } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(spacing.pillRadius),
                modifier = Modifier.weight(1f),
                enabled = enabled,
                singleLine = true
            )
            OutlinedTextField(
                value = detailProduk.stok,
                onValueChange = { raw ->
                    touchedStok = true
                    onValueChange(detailProduk.copy(stok = raw.filter { it.isDigit() }))
                },
                label = { Text("Jumlah Stok *") },
                isError = stokErr,
                supportingText = if (stokErr) { { Text("Isi angka 0 atau lebih") } } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(spacing.pillRadius),
                modifier = Modifier.weight(1f),
                enabled = enabled,
                singleLine = true
            )
        }

        OutlinedTextField(
            value = detailProduk.satuan,
            onValueChange = {
                touchedSatuan = true
                onValueChange(detailProduk.copy(satuan = it))
            },
            label = { Text("Satuan * (pcs, bungkus, kg)") },
            isError = satuanErr,
            supportingText = if (satuanErr) { { Text("Isi satuan jual, misalnya pcs atau kg.") } } else null,
            shape = RoundedCornerShape(spacing.pillRadius),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedButton(
            onClick = { imagePicker.launch("image/*") },
            enabled = enabled,
            shape = RoundedCornerShape(spacing.pillRadius),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = spacing.minTouchTarget)
        ) {
            Icon(Icons.Default.Image, contentDescription = null)
            Spacer(modifier = Modifier.width(spacing.xs))
            Text(
                if (detailProduk.gambarPath.isBlank()) "Pilih Foto Barang (Opsional)" else "Ganti Foto Barang",
                maxLines = 2
            )
        }

        AnimatedVisibility(visible = detailProduk.gambarPath.isNotBlank()) {
            Text(
                text = "Foto tersimpan: ${File(detailProduk.gambarPath).name}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (enabled) {
            Text(
                text = stringResource(R.string.required_field),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
