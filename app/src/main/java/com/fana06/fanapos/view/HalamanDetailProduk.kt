package com.fana06.fanapos.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataProduk
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.view.route.DestinasiDetailProduk
import com.fana06.fanapos.viewmodel.DetailProdukViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.StatusUiDetailProduk
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailProduk(
    isOwner: Boolean,
    navigateToEditProduk: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.getSatuProduk()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiDetailProduk.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            val state = viewModel.statusUiDetail
            if (isOwner && state is StatusUiDetailProduk.Success) {
                FloatingActionButton(
                    onClick = { navigateToEditProduk(state.produk.idProduk) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                ) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.btn_ubah))
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        BodyDetailProduk(
            statusUi = viewModel.statusUiDetail,
            isOwner = isOwner,
            errorAksi = viewModel.pesanErrorAksi,
            onAdjustStok = { stokText ->
                coroutineScope.launch {
                    val ok = viewModel.ubahStok(stokText)
                    if (ok) {
                        snackbarHostState.showSnackbar("Stok barang berhasil diperbarui")
                    }
                }
            },
            onDelete = {
                coroutineScope.launch {
                    if (viewModel.hapusSatuProduk()) {
                        navigateBack()
                    } else {
                        snackbarHostState.showSnackbar(
                            viewModel.pesanErrorAksi ?: "Gagal menghapus barang"
                        )
                    }
                }
            },
            retryAction = viewModel::getSatuProduk,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        )
    }
}

@Composable
private fun BodyDetailProduk(
    statusUi: StatusUiDetailProduk,
    isOwner: Boolean,
    errorAksi: String?,
    onAdjustStok: (String) -> Unit,
    onDelete: () -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }
        var showStokDialog by rememberSaveable { mutableStateOf(false) }

        when (statusUi) {
            is StatusUiDetailProduk.Loading -> LoadingScreen()
            is StatusUiDetailProduk.Error -> ErrorScreen(pesan = statusUi.pesan, retryAction = retryAction)
            is StatusUiDetailProduk.Success -> {
                val produk = statusUi.produk
                DetailDataProdukCard(produk = produk, modifier = Modifier.fillMaxWidth())

                if (!errorAksi.isNullOrBlank()) {
                    ErrorBanner(message = errorAksi)
                }

                if (isOwner) {
                    Button(
                        onClick = { showStokDialog = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Inventory, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Atur Jumlah Stok", style = MaterialTheme.typography.titleSmall)
                    }

                    OutlinedButton(
                        onClick = { deleteConfirmationRequired = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Hapus Barang Ini", style = MaterialTheme.typography.titleSmall)
                    }
                }

                if (showStokDialog) {
                    var stokText by remember(produk.stok) { mutableStateOf(produk.stok.toString()) }
                    val currentVal = stokText.toIntOrNull() ?: 0
                    AlertDialog(
                        onDismissRequest = { showStokDialog = false },
                        title = { Text("Atur Stok: ${produk.namaProduk}", fontWeight = FontWeight.Bold) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Stok saat ini: ${produk.stok} ${produk.satuan}")
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(onClick = {
                                        if (currentVal > 0) stokText = (currentVal - 1).toString()
                                    }) { Text("-1") }
                                    OutlinedTextField(
                                        value = stokText,
                                        onValueChange = { stokText = it.filter { ch -> ch.isDigit() } },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(onClick = {
                                        stokText = (currentVal + 1).toString()
                                    }) { Text("+1") }
                                }
                            }
                        },
                        confirmButton = {
                            Button(onClick = {
                                showStokDialog = false
                                onAdjustStok(stokText)
                            }) { Text(stringResource(R.string.btn_simpan)) }
                        },
                        dismissButton = {
                            OutlinedButton(onClick = { showStokDialog = false }) { Text(stringResource(R.string.btn_batal)) }
                        }
                    )
                }

                if (deleteConfirmationRequired) {
                    ConfirmDeleteDialog(
                        title = stringResource(R.string.perhatian),
                        message = "Apakah Anda yakin ingin menghapus barang \"${produk.namaProduk}\"?",
                        onConfirm = {
                            deleteConfirmationRequired = false
                            onDelete()
                        },
                        onDismiss = { deleteConfirmationRequired = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailDataProdukCard(
    produk: DataProduk,
    modifier: Modifier = Modifier
) {
    val imageFile = remember(produk.gambarPath) {
        produk.gambarPath?.let { File(it) }?.takeIf { it.exists() }
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (imageFile != null) {
                AsyncImage(
                    model = imageFile,
                    contentDescription = produk.namaProduk,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
            BarisDetailItem("Nama Barang", produk.namaProduk)
            BarisDetailItem("Kode Barang", produk.kodeProduk)
            BarisDetailItem("Kelompok", produk.namaKategori)
            BarisDetailItem("Harga Jual", Formatters.formatRupiah(produk.harga))
            BarisDetailItem("Stok Tersedia", "${produk.stok} ${produk.satuan}")
        }
    }
}

@Composable
private fun BarisDetailItem(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.weight(1f))
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
    }
}
