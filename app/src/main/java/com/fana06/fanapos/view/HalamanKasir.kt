package com.fana06.fanapos.view

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.fana06.fanapos.R
import com.fana06.fanapos.repositori.LocalFileStorage
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.tabular
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.view.route.DestinasiKasir
import com.fana06.fanapos.viewmodel.KasirViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.StatusUiKasir
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalamanKasir(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KasirViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    var showCheckoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.transaksiSelesai) {
        if (viewModel.transaksiSelesai != null) {
            showCheckoutDialog = false
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiKasir.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        bottomBar = {
            val hasItems = viewModel.keranjang.isNotEmpty()
            val checkoutInteraction = remember { MutableInteractionSource() }
            ThumbZoneBottomBar(containerColor = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    if (hasItems) {
                        IconButton(
                            onClick = viewModel::kosongkanKeranjang,
                            modifier = Modifier.size(spacing.minTouchTarget)
                        ) {
                            Icon(
                                Icons.Default.DeleteSweep,
                                contentDescription = "Kosongkan keranjang",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasItems) "${viewModel.totalItem} barang dipilih" else "Pilih barang di atas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = Formatters.formatRupiah(viewModel.totalBelanja),
                            style = MaterialTheme.typography.titleLarge.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = { showCheckoutDialog = true },
                        enabled = hasItems,
                        interactionSource = checkoutInteraction,
                        modifier = Modifier
                            .defaultMinSize(minHeight = spacing.primaryButtonHeight)
                            .pressScale(checkoutInteraction),
                        shape = RoundedCornerShape(spacing.pillRadius),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Bayar Sekarang",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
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
                    placeholder = "Cari nama barang..."
                )
                AnimatedVisibility(visible = viewModel.pesanError != null && !showCheckoutDialog) {
                    viewModel.pesanError?.let {
                        ErrorBanner(message = it, onDismiss = viewModel::clearError)
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = spacing.md),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                item {
                    FilterChip(
                        selected = viewModel.selectedKategoriId == null,
                        onClick = { viewModel.onSelectKategori(null) },
                        label = { Text("Semua Barang", maxLines = 1) },
                        modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                    )
                }
                items(viewModel.daftarKategori, key = { it.idKategori }) { kat ->
                    FilterChip(
                        selected = viewModel.selectedKategoriId == kat.idKategori,
                        onClick = {
                            val next = if (viewModel.selectedKategoriId == kat.idKategori) null else kat.idKategori
                            viewModel.onSelectKategori(next)
                        },
                        label = { Text(kat.namaKategori, maxLines = 1) },
                        modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.xs))

            Box(modifier = Modifier.weight(1f)) {
                FanaStateTransition(targetState = viewModel.statusUiKasir) { status ->
                    when (status) {
                        is StatusUiKasir.Loading -> LoadingScreen(
                            message = "Sedang memuat daftar barang kasir..."
                        )
                        is StatusUiKasir.Error -> ErrorScreen(
                            pesan = status.pesan,
                            retryAction = viewModel::loadCatalog,
                            actionHint = "Periksa koneksi atau server lokal, lalu ketuk Coba Lagi."
                        )
                        is StatusUiKasir.Success -> {
                            if (status.produk.isEmpty()) {
                                val isFiltered = viewModel.searchQuery.isNotBlank() || viewModel.selectedKategoriId != null
                                EmptyStateBox(
                                    title = if (isFiltered) "Barang tidak ditemukan" else "Barang belum tersedia",
                                    subtitle = if (isFiltered) {
                                        "Ubah kata pencarian atau pilih Semua Barang untuk melihat daftar lengkap."
                                    } else {
                                        "Buka menu Barang di beranda untuk menambahkan produk pertama Anda."
                                    },
                                    modifier = Modifier.padding(horizontal = spacing.md)
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(
                                        start = spacing.md,
                                        end = spacing.md,
                                        top = spacing.xxs,
                                        bottom = spacing.md
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                                ) {
                                    items(status.produk, key = { it.idProduk }) { produk ->
                                        val inCartQty = viewModel.keranjang
                                            .firstOrNull { it.produk.idProduk == produk.idProduk }
                                            ?.jumlah ?: 0
                                        val imageFile = remember(produk.gambarPath) {
                                            produk.gambarPath?.let { File(it) }?.takeIf { it.exists() }
                                        }
                                        val stockTone = when {
                                            produk.stok <= 0 -> StatusTone.DANGER
                                            produk.stok <= 5 -> StatusTone.WARNING
                                            else -> StatusTone.SUCCESS
                                        }

                                        Card(
                                            shape = RoundedCornerShape(spacing.cardRadius),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(
                                                width = if (inCartQty > 0) 1.5.dp else 1.dp,
                                                color = if (inCartQty > 0) MaterialTheme.colorScheme.primary else semantic.outlineSubtle
                                            ),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(spacing.sm)
                                                    .animateContentSize(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(54.dp)
                                                        .clip(RoundedCornerShape(spacing.pillRadius))
                                                        .background(
                                                            if (inCartQty > 0) MaterialTheme.colorScheme.primaryContainer
                                                            else semantic.surfaceSubtle
                                                        ),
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
                                                            tint = if (inCartQty > 0) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(24.dp)
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.width(spacing.sm))

                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Text(
                                                        produk.namaProduk,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${Formatters.formatRupiah(produk.harga)} / ${produk.satuan}",
                                                        style = MaterialTheme.typography.titleSmall.tabular(),
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    StatusBadge(
                                                        text = if (produk.stok > 0) "Stok: ${produk.stok} ${produk.satuan}" else "Stok Habis",
                                                        tone = stockTone
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(spacing.xs))

                                                if (inCartQty > 0) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        FilledTonalIconButton(
                                                            onClick = {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                viewModel.ubahJumlahKeranjang(produk.idProduk, -1)
                                                            },
                                                            modifier = Modifier.size(spacing.minTouchTarget)
                                                        ) {
                                                            Icon(Icons.Default.Remove, contentDescription = "Kurangi ${produk.namaProduk}")
                                                        }
                                                        Text(
                                                            text = inCartQty.toString(),
                                                            style = MaterialTheme.typography.titleLarge.tabular(),
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = spacing.xs)
                                                        )
                                                        FilledTonalIconButton(
                                                            onClick = {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                viewModel.ubahJumlahKeranjang(produk.idProduk, 1)
                                                            },
                                                            modifier = Modifier.size(spacing.minTouchTarget)
                                                        ) {
                                                            Icon(Icons.Default.Add, contentDescription = "Tambah ${produk.namaProduk}")
                                                        }
                                                    }
                                                } else {
                                                    val addInteraction = remember { MutableInteractionSource() }
                                                    Button(
                                                        onClick = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            viewModel.tambahKeKeranjang(produk)
                                                        },
                                                        enabled = produk.stok > 0,
                                                        interactionSource = addInteraction,
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                                        modifier = Modifier
                                                            .defaultMinSize(minHeight = spacing.minTouchTarget)
                                                            .pressScale(addInteraction),
                                                        shape = RoundedCornerShape(spacing.pillRadius)
                                                    ) {
                                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            if (produk.stok > 0) "Tambah" else "Habis",
                                                            maxLines = 1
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

    if (showCheckoutDialog) {
        val bayarKurang = viewModel.metodeBayar == "Tunai" &&
            viewModel.jumlahBayarText.isNotBlank() &&
            (viewModel.jumlahBayarAngka ?: 0.0) < viewModel.totalBelanja

        AlertDialog(
            onDismissRequest = { if (!viewModel.isSubmitting) showCheckoutDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Rincian Pembayaran",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 2
                    )
                    TextButton(
                        onClick = {
                            viewModel.kosongkanKeranjang()
                            showCheckoutDialog = false
                        },
                        modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Kosongkan")
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    viewModel.keranjang.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.produk.namaProduk, fontWeight = FontWeight.SemiBold, maxLines = 2)
                                Text(
                                    "${item.jumlah} x ${Formatters.formatRupiah(item.produk.harga)}",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(spacing.xs))
                            Text(
                                Formatters.formatRupiah(item.subtotal),
                                style = MaterialTheme.typography.bodyLarge.tabular(),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    HorizontalDivider(color = semantic.outlineSubtle)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Belanja", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            Formatters.formatRupiah(viewModel.totalBelanja),
                            style = MaterialTheme.typography.titleLarge.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text("Pilih Cara Bayar:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(spacing.xxs)
                    ) {
                        listOf(
                            "Tunai" to Icons.Default.Payments,
                            "QRIS" to Icons.Default.QrCode2,
                            "Transfer" to Icons.Default.AccountBalance
                        ).forEach { (metode, icon) ->
                            FilterChip(
                                selected = viewModel.metodeBayar == metode,
                                onClick = { viewModel.onMetodeBayarChange(metode) },
                                leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(metode) },
                                modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = viewModel.jumlahBayarText,
                        onValueChange = viewModel::onJumlahBayarChange,
                        label = {
                            Text(
                                if (viewModel.metodeBayar == "Tunai") "Uang Diterima (Rp)"
                                else "Nominal Bayar (Opsional)"
                            )
                        },
                        isError = bayarKurang,
                        supportingText = if (bayarKurang) {
                            { Text("Uang diterima kurang dari total. Gunakan tombol Uang Pas atau nominal lebih besar.") }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(spacing.pillRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        item {
                            OutlinedButton(
                                onClick = { viewModel.onJumlahBayarChange(viewModel.totalBelanja.toLong().toString()) },
                                shape = RoundedCornerShape(spacing.pillRadius),
                                modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                            ) {
                                Text("Uang Pas", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        items(listOf(10000L, 20000L, 50000L, 100000L)) { nominal ->
                            OutlinedButton(
                                onClick = { viewModel.onJumlahBayarChange(nominal.toString()) },
                                shape = RoundedCornerShape(spacing.pillRadius),
                                modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                            ) {
                                Text(Formatters.formatRupiah(nominal.toDouble()))
                            }
                        }
                    }
                    AnimatedVisibility(
                        visible = (viewModel.jumlahBayarAngka ?: 0.0) >= viewModel.totalBelanja &&
                            viewModel.jumlahBayarText.isNotBlank()
                    ) {
                        Surface(
                            color = semantic.successContainer,
                            shape = RoundedCornerShape(spacing.pillRadius),
                            border = BorderStroke(1.dp, semantic.success.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(spacing.sm),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = semantic.success,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "Uang Kembali",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = semantic.success
                                    )
                                }
                                Text(
                                    Formatters.formatRupiah(viewModel.kembalian),
                                    style = MaterialTheme.typography.headlineMedium.tabular(),
                                    fontWeight = FontWeight.Bold,
                                    color = semantic.success
                                )
                            }
                        }
                    }
                    AnimatedVisibility(visible = viewModel.pesanError != null) {
                        viewModel.pesanError?.let {
                            ErrorBanner(message = it, onDismiss = viewModel::clearError)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::simpanTransaksi,
                    enabled = !viewModel.isSubmitting,
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                ) {
                    if (viewModel.isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Selesaikan Penjualan", fontWeight = FontWeight.Bold, maxLines = 2)
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showCheckoutDialog = false },
                    enabled = !viewModel.isSubmitting,
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                ) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }

    viewModel.transaksiSelesai?.let { trx ->
        ReceiptPdfDialog(
            transaksi = trx,
            onOpenPdf = {
                LocalFileStorage.generateReceiptPdf(context, trx)
                    .onSuccess { file ->
                        LocalFileStorage.openPdf(context, file).onFailure {
                            Toast.makeText(context, "Pasang aplikasi pembaca PDF di HP Anda.", Toast.LENGTH_LONG).show()
                        }
                    }
                    .onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Gagal membuat PDF. Coba lagi.", Toast.LENGTH_SHORT).show()
                    }
            },
            onSharePdf = {
                LocalFileStorage.generateReceiptPdf(context, trx)
                    .onSuccess { file ->
                        LocalFileStorage.sharePdf(context, file).onFailure {
                            Toast.makeText(context, "Gagal membagikan PDF. Coba lagi.", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Gagal membagikan PDF. Coba lagi.", Toast.LENGTH_SHORT).show()
                    }
            },
            onDismiss = viewModel::tutupDialogNota
        )
    }
}
