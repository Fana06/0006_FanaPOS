package com.fana06.fanapos.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataProduk
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.tabular
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.view.route.DestinasiProduk
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.ProdukViewModel
import com.fana06.fanapos.viewmodel.StatusUiProduk
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanProduk(
    isOwner: Boolean,
    navigateToEntryProduk: () -> Unit,
    navigateToDetailProduk: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val spacing = FanaTheme.spacing

    LaunchedEffect(Unit) {
        viewModel.loadProduk()
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiProduk.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = {
            if (isOwner) {
                val addInteraction = remember { MutableInteractionSource() }
                ThumbZoneBottomBar {
                    Button(
                        onClick = navigateToEntryProduk,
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
                            text = stringResource(R.string.title_entry_produk),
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
                    placeholder = "Cari nama atau kode barang..."
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = spacing.md),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                item {
                    FilterChip(
                        selected = viewModel.selectedKategoriId == null && !viewModel.stokMenipisSaja,
                        onClick = {
                            viewModel.onToggleStokMenipis(false)
                            viewModel.onSelectKategori(null)
                        },
                        label = { Text("Semua") },
                        modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                    )
                }
                item {
                    FilterChip(
                        selected = viewModel.stokMenipisSaja,
                        onClick = { viewModel.onToggleStokMenipis(!viewModel.stokMenipisSaja) },
                        label = { Text("Hampir Habis") },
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
                        label = { Text(kat.namaKategori) },
                        modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.xs))

            Box(modifier = Modifier.weight(1f)) {
                FanaStateTransition(targetState = viewModel.statusUiProduk) { status ->
                    when (status) {
                        is StatusUiProduk.Loading -> LoadingScreen(
                            message = "Sedang memuat daftar barang toko..."
                        )
                        is StatusUiProduk.Error -> ErrorScreen(
                            pesan = status.pesan,
                            retryAction = viewModel::loadProduk,
                            actionHint = "Periksa koneksi ke server toko, lalu ketuk Coba Lagi."
                        )
                        is StatusUiProduk.Success -> {
                            if (status.daftarProduk.isEmpty()) {
                                val isFiltered = viewModel.searchQuery.isNotBlank() ||
                                    viewModel.stokMenipisSaja ||
                                    viewModel.selectedKategoriId != null
                                EmptyStateBox(
                                    title = if (isFiltered) "Barang tidak ditemukan" else "Belum ada data barang",
                                    subtitle = when {
                                        isFiltered -> "Ubah kata pencarian atau pilih filter Semua untuk menampilkan seluruh barang."
                                        isOwner -> "Ketuk tombol 'Tambah Barang Baru' di bawah untuk memasukkan barang pertama Anda."
                                        else -> "Minta pemilik toko menambahkan barang terlebih dahulu."
                                    },
                                    modifier = Modifier.padding(horizontal = spacing.md)
                                )
                            } else {
                                DaftarProduk(
                                    itemProduk = status.daftarProduk,
                                    onProdukClick = { navigateToDetailProduk(it.idProduk) },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DaftarProduk(
    itemProduk: List<DataProduk>,
    onProdukClick: (DataProduk) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = FanaTheme.spacing
    val lowStockCount = itemProduk.count { it.stok <= 5 }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.xs),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xxs)
            ) {
                StatusBadge(text = "${itemProduk.size} barang", tone = StatusTone.INFO)
                if (lowStockCount > 0) {
                    StatusBadge(text = "$lowStockCount perlu restok", tone = StatusTone.WARNING)
                }
            }
        }

        items(items = itemProduk, key = { it.idProduk }) { produk ->
            ItemProdukCard(
                produk = produk,
                onClick = { onProdukClick(produk) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ItemProdukCard(
    produk: DataProduk,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageFile = remember(produk.gambarPath) {
        produk.gambarPath?.let { File(it) }?.takeIf { it.exists() }
    }
    val interactionSource = remember { MutableInteractionSource() }
    val spacing = FanaTheme.spacing
    val semantic = FanaTheme.colors

    val (stockText, stockTone) = when {
        produk.stok <= 0 -> "Stok Habis (0 ${produk.satuan})" to StatusTone.DANGER
        produk.stok <= 5 -> "Hampir Habis: ${produk.stok} ${produk.satuan}" to StatusTone.WARNING
        else -> "Stok: ${produk.stok} ${produk.satuan}" to StatusTone.SUCCESS
    }

    Card(
        modifier = modifier
            .pressScale(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            ),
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
                    .size(64.dp)
                    .clip(RoundedCornerShape(spacing.pillRadius))
                    .background(semantic.surfaceSubtle),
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
                    text = "${produk.namaKategori} • ${produk.kodeProduk}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = Formatters.formatRupiah(produk.harga),
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                StatusBadge(text = stockText, tone = stockTone)
            }

            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
