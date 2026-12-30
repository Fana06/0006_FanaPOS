package com.fana06.fanapos.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataProduk
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.tabular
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
    val spacing = FanaTheme.spacing
    val semantic = FanaTheme.colors

    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }
    var showStokDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.getSatuProduk()
    }

    val currentProduk = (viewModel.statusUiDetail as? StatusUiDetailProduk.Success)?.produk

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiDetailProduk.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        bottomBar = {
            if (isOwner && currentProduk != null) {
                val stokInteraction = remember { MutableInteractionSource() }
                ThumbZoneBottomBar {
                    Button(
                        onClick = { showStokDialog = true },
                        interactionSource = stokInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = spacing.primaryButtonHeight)
                            .pressScale(stokInteraction),
                        shape = RoundedCornerShape(spacing.pillRadius)
                    ) {
                        Icon(Icons.Default.Inventory, contentDescription = null)
                        Spacer(modifier = Modifier.width(spacing.xs))
                        Text(
                            "Atur Jumlah Stok",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        ActionChipButton(
                            text = stringResource(R.string.btn_ubah),
                            icon = Icons.Default.Edit,
                            onClick = { navigateToEditProduk(currentProduk.idProduk) },
                            tint = semantic.info,
                            modifier = Modifier.weight(1f)
                        )
                        ActionChipButton(
                            text = "Hapus Barang Ini",
                            icon = Icons.Default.Delete,
                            onClick = { deleteConfirmationRequired = true },
                            tint = semantic.danger,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        FanaStateTransition(
            targetState = viewModel.statusUiDetail,
            modifier = Modifier.padding(innerPadding)
        ) { status ->
            when (status) {
                is StatusUiDetailProduk.Loading -> LoadingScreen(
                    message = "Sedang memuat detail barang..."
                )
                is StatusUiDetailProduk.Error -> ErrorScreen(
                    pesan = status.pesan,
                    retryAction = viewModel::getSatuProduk,
                    actionHint = "Periksa koneksi ke server toko, lalu ketuk Coba Lagi."
                )
                is StatusUiDetailProduk.Success -> {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.md)
                    ) {
                        DetailDataProdukCard(produk = status.produk, modifier = Modifier.fillMaxWidth())

                        AnimatedVisibility(visible = !viewModel.pesanErrorAksi.isNullOrBlank()) {
                            viewModel.pesanErrorAksi?.let { ErrorBanner(message = it) }
                        }
                    }
                }
            }
        }
    }

    if (showStokDialog && currentProduk != null) {
        var stokText by remember(currentProduk.stok) { mutableStateOf(currentProduk.stok.toString()) }
        val currentVal = stokText.toIntOrNull() ?: 0
        AlertDialog(
            onDismissRequest = { showStokDialog = false },
            title = {
                Text(
                    "Atur Stok: ${currentProduk.namaProduk}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text(
                        "Stok saat ini: ${currentProduk.stok} ${currentProduk.satuan}. Ketik angka baru atau gunakan tombol -1 / +1.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        OutlinedButton(
                            onClick = { if (currentVal > 0) stokText = (currentVal - 1).toString() },
                            shape = RoundedCornerShape(spacing.pillRadius),
                            modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                        ) { Text("-1", fontWeight = FontWeight.Bold) }
                        OutlinedTextField(
                            value = stokText,
                            onValueChange = { stokText = it.filter { ch -> ch.isDigit() } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(spacing.pillRadius),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { stokText = (currentVal + 1).toString() },
                            shape = RoundedCornerShape(spacing.pillRadius),
                            modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                        ) { Text("+1", fontWeight = FontWeight.Bold) }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStokDialog = false
                        coroutineScope.launch {
                            if (viewModel.ubahStok(stokText)) {
                                snackbarHostState.showSnackbar("Stok barang berhasil diperbarui")
                            }
                        }
                    },
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                ) { Text(stringResource(R.string.btn_simpan)) }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showStokDialog = false },
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                ) { Text(stringResource(R.string.btn_batal)) }
            }
        )
    }

    if (deleteConfirmationRequired && currentProduk != null) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.perhatian),
            message = "Apakah Anda yakin ingin menghapus barang \"${currentProduk.namaProduk}\"?",
            onConfirm = {
                deleteConfirmationRequired = false
                coroutineScope.launch {
                    if (viewModel.hapusSatuProduk()) {
                        navigateBack()
                    } else {
                        snackbarHostState.showSnackbar(
                            viewModel.pesanErrorAksi ?: "Gagal menghapus barang. Coba lagi nanti."
                        )
                    }
                }
            },
            onDismiss = { deleteConfirmationRequired = false }
        )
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
    val spacing = FanaTheme.spacing
    val semantic = FanaTheme.colors

    val (stockText, stockTone) = when {
        produk.stok <= 0 -> "Stok Habis (0 ${produk.satuan})" to StatusTone.DANGER
        produk.stok <= 5 -> "Hampir Habis: ${produk.stok} ${produk.satuan}" to StatusTone.WARNING
        else -> "${produk.stok} ${produk.satuan}" to StatusTone.SUCCESS
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semantic.outlineSubtle),
        shape = RoundedCornerShape(spacing.cardRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            if (imageFile != null) {
                AsyncImage(
                    model = imageFile,
                    contentDescription = produk.namaProduk,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(spacing.pillRadius))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = produk.namaProduk,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${produk.namaKategori} • ${produk.kodeProduk}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(spacing.xs))
                StatusBadge(text = stockText, tone = stockTone)
            }

            Text(
                text = Formatters.formatRupiah(produk.harga),
                style = MaterialTheme.typography.headlineLarge.tabular(),
                color = MaterialTheme.colorScheme.primary
            )

            HorizontalDivider(color = semantic.outlineSubtle)

            BarisDetailItem("Kode Barang", produk.kodeProduk)
            BarisDetailItem("Kelompok", produk.namaKategori)
            BarisDetailItem("Satuan Jual", produk.satuan)
            BarisDetailItem("Stok Tersedia", "${produk.stok} ${produk.satuan}")
        }
    }
}

@Composable
private fun BarisDetailItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(FanaTheme.spacing.xs))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End
        )
    }
}
