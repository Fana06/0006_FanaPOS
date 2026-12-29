package com.fana06.fanapos.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DetailKeuangan
import com.fana06.fanapos.modeldata.UiStateKeuangan
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.view.route.DestinasiEntryKeuangan
import com.fana06.fanapos.viewmodel.EntryKeuanganViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEntryKeuangan(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryKeuanganViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val spacing = FanaTheme.spacing
    val saveInteraction = remember { MutableInteractionSource() }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiEntryKeuangan.titleRes),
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
                            if (viewModel.simpanCatatan()) {
                                navigateBack()
                            }
                        }
                    },
                    enabled = viewModel.uiStateKeuangan.isEntryValid && !viewModel.isLoading,
                    interactionSource = saveInteraction,
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(spacing.primaryButtonHeight)
                        .pressScale(saveInteraction)
                ) {
                    Text(
                        text = if (viewModel.isLoading) "Menyimpan..." else stringResource(R.string.btn_simpan),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        EntryKeuanganBody(
            uiStateKeuangan = viewModel.uiStateKeuangan,
            pesanError = viewModel.pesanError,
            onKeuanganValueChange = viewModel::updateUiState,
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

@Composable
fun EntryKeuanganBody(
    uiStateKeuangan: UiStateKeuangan,
    pesanError: String?,
    onKeuanganValueChange: (DetailKeuangan) -> Unit,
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

        Card(
            shape = RoundedCornerShape(spacing.cardRadius),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, semantic.outlineSubtle)
        ) {
            FormCatatanKeuangan(
                detailKeuangan = uiStateKeuangan.detailKeuangan,
                onValueChange = onKeuanganValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md)
            )
        }
    }
}

@Composable
fun FormCatatanKeuangan(
    detailKeuangan: DetailKeuangan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailKeuangan) -> Unit = {},
    enabled: Boolean = true
) {
    val spacing = FanaTheme.spacing
    var touchedNominal by remember { mutableStateOf(false) }
    var touchedKeterangan by remember { mutableStateOf(false) }
    var touchedTanggal by remember { mutableStateOf(false) }

    val jumlahNum = detailKeuangan.jumlah.toDoubleOrNull()
    val jumlahErr = touchedNominal && (jumlahNum == null || jumlahNum <= 0)
    val keteranganErr = touchedKeterangan && detailKeuangan.keterangan.isBlank()
    val tglTrim = detailKeuangan.tanggal.trim()
    val tanggalErr = touchedTanggal && tglTrim.isNotEmpty() && !Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(tglTrim)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        Text("Jenis Catatan *", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            FilterChip(
                selected = detailKeuangan.jenis == "pemasukan",
                onClick = { onValueChange(detailKeuangan.copy(jenis = "pemasukan")) },
                label = { Text("Uang Masuk") },
                enabled = enabled
            )
            FilterChip(
                selected = detailKeuangan.jenis == "pengeluaran",
                onClick = { onValueChange(detailKeuangan.copy(jenis = "pengeluaran")) },
                label = { Text("Uang Keluar") },
                enabled = enabled
            )
        }

        OutlinedTextField(
            value = detailKeuangan.jumlah,
            onValueChange = { raw ->
                touchedNominal = true
                onValueChange(detailKeuangan.copy(jumlah = raw.filter { it.isDigit() || it == '.' }))
            },
            label = { Text("Nominal Uang (Rp) *") },
            placeholder = { Text("Contoh: 50000") },
            isError = jumlahErr,
            supportingText = if (jumlahErr) { { Text("Masukkan nominal lebih dari 0") } } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(spacing.pillRadius),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedTextField(
            value = detailKeuangan.keterangan,
            onValueChange = {
                touchedKeterangan = true
                onValueChange(detailKeuangan.copy(keterangan = it))
            },
            label = { Text("Keterangan *") },
            placeholder = { Text("Contoh: Belanja plastik & bahan baku") },
            isError = keteranganErr,
            supportingText = if (keteranganErr) { { Text("Keterangan wajib diisi") } } else null,
            shape = RoundedCornerShape(spacing.pillRadius),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            minLines = 2
        )

        OutlinedTextField(
            value = detailKeuangan.tanggal,
            onValueChange = {
                touchedTanggal = true
                onValueChange(detailKeuangan.copy(tanggal = it))
            },
            label = { Text("Tanggal (YYYY-MM-DD)") },
            placeholder = { Text("Contoh: 2026-12-29") },
            isError = tanggalErr,
            supportingText = if (tanggalErr) { { Text("Format harus YYYY-MM-DD (misal 2026-12-29)") } } else null,
            shape = RoundedCornerShape(spacing.pillRadius),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        Text(
            text = stringResource(R.string.required_field),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
