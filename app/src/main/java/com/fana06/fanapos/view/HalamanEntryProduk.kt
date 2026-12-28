package com.fana06.fanapos.view

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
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

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiEntryProduk.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        EntryProdukBody(
            uiStateProduk = viewModel.uiStateProduk,
            daftarKategori = viewModel.daftarKategori,
            isLoading = viewModel.isLoading,
            pesanError = viewModel.pesanError,
            onProdukValueChange = viewModel::updateUiState,
            onNavigateToKategori = navigateToKategori,
            onSaveClick = {
                coroutineScope.launch {
                    if (viewModel.simpanProduk()) {
                        navigateBack()
                    }
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

@Composable
fun EntryProdukBody(
    uiStateProduk: UiStateProduk,
    daftarKategori: List<DataKategori>,
    isLoading: Boolean,
    pesanError: String?,
    onProdukValueChange: (DetailProduk) -> Unit,
    onNavigateToKategori: (() -> Unit)? = null,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium))
    ) {
        if (!pesanError.isNullOrBlank()) {
            ErrorBanner(message = pesanError)
        }

        if (daftarKategori.isEmpty() && onNavigateToKategori != null) {
            EmptyStateBox(
                title = "Belum ada Kelompok Barang (Kategori)",
                subtitle = "Buat dulu kelompok barang sebelum menambahkan produk"
            )
            OutlinedButton(
                onClick = onNavigateToKategori,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Buat Kelompok Barang Sekarang")
            }
        }

        FormTambahProduk(
            detailProduk = uiStateProduk.detailProduk,
            daftarKategori = daftarKategori,
            onValueChange = onProdukValueChange,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onSaveClick,
            enabled = uiStateProduk.isEntryValid && !isLoading,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = if (isLoading) "Menyimpan..." else stringResource(R.string.btn_simpan),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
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
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            LocalFileStorage.saveProductImage(context, uri)
                .onSuccess { path ->
                    onValueChange(detailProduk.copy(gambarPath = path))
                    Toast.makeText(context, "Foto barang berhasil disimpan", Toast.LENGTH_SHORT).show()
                }
                .onFailure { err ->
                    Toast.makeText(context, err.localizedMessage ?: "Gagal menyimpan foto", Toast.LENGTH_SHORT).show()
                }
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Pilih Kelompok Barang *", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(daftarKategori, key = { it.idKategori }) { kat ->
                FilterChip(
                    selected = detailProduk.idKategori == kat.idKategori,
                    onClick = { onValueChange(detailProduk.copy(idKategori = kat.idKategori)) },
                    label = { Text(kat.namaKategori) },
                    enabled = enabled
                )
            }
        }

        OutlinedTextField(
            value = detailProduk.kodeProduk,
            onValueChange = { onValueChange(detailProduk.copy(kodeProduk = it)) },
            label = { Text("Kode Barang * (contoh: BRG-01)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedTextField(
            value = detailProduk.namaProduk,
            onValueChange = { onValueChange(detailProduk.copy(namaProduk = it)) },
            label = { Text("Nama Barang *") },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = detailProduk.harga,
                onValueChange = { raw ->
                    onValueChange(detailProduk.copy(harga = raw.filter { it.isDigit() || it == '.' }))
                },
                label = { Text("Harga Jual *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                enabled = enabled,
                singleLine = true
            )
            OutlinedTextField(
                value = detailProduk.stok,
                onValueChange = { raw ->
                    onValueChange(detailProduk.copy(stok = raw.filter { it.isDigit() }))
                },
                label = { Text("Jumlah Stok *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                enabled = enabled,
                singleLine = true
            )
        }

        OutlinedTextField(
            value = detailProduk.satuan,
            onValueChange = { onValueChange(detailProduk.copy(satuan = it)) },
            label = { Text("Satuan * (pcs, bungkus, kg)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedButton(
            onClick = { imagePicker.launch("image/*") },
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.Image, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (detailProduk.gambarPath.isBlank()) "Pilih Foto Barang (Opsional)" else "Ganti Foto Barang")
        }

        if (detailProduk.gambarPath.isNotBlank()) {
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

        HorizontalDivider()
    }
}
