package com.fana06.fanapos.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataDetailTransaksi
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.tabular
import com.fana06.fanapos.utils.Formatters

enum class StatusTone {
    SUCCESS,
    WARNING,
    DANGER,
    INFO,
    NEUTRAL
}

/**
 * Micro-interaction: skala halus saat disentuh untuk memberi umpan balik taktil pada tombol/kartu.
 */
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.97f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Transisi halus antar status UI (Loading -> Error / Success).
 */
@Composable
fun <T> FanaStateTransition(
    targetState: T,
    modifier: Modifier = Modifier,
    contentKey: (T) -> Any? = { it?.let { it::class } },
    content: @Composable (T) -> Unit
) {
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        contentKey = contentKey,
        transitionSpec = {
            (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 18 }) togetherWith
                fadeOut(tween(150))
        },
        label = "fanaStateTransition"
    ) { state ->
        content(state)
    }
}

/**
 * Area aksi utama di bagian bawah layar (Thumb Zone) agar mudah dijangkau satu tangan.
 */
@Composable
fun ThumbZoneBottomBar(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            HorizontalDivider(thickness = 1.dp, color = FanaTheme.colors.outlineSubtle)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = FanaTheme.spacing.md, vertical = FanaTheme.spacing.sm),
                verticalArrangement = Arrangement.spacedBy(FanaTheme.spacing.xs),
                content = content
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
    showIcon: Boolean = true
) {
    val semantic = FanaTheme.colors
    val (bg, fg, icon) = when (tone) {
        StatusTone.SUCCESS -> Triple(semantic.successContainer, semantic.success, Icons.Default.CheckCircle)
        StatusTone.WARNING -> Triple(semantic.warningContainer, semantic.warning, Icons.Default.WarningAmber)
        StatusTone.DANGER -> Triple(semantic.dangerContainer, semantic.danger, Icons.Default.Cancel)
        StatusTone.INFO -> Triple(semantic.infoContainer, semantic.info, Icons.Default.Info)
        StatusTone.NEUTRAL -> Triple(semantic.surfaceSubtle, MaterialTheme.colorScheme.onSurfaceVariant, null)
    }

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(100.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showIcon && icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LoadingScreen(
    message: String = "Sedang memuat data terbaru...",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(FanaTheme.spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(FanaTheme.spacing.sm)
        ) {
            CircularProgressIndicator(strokeWidth = 3.dp)
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ErrorScreen(
    pesan: String = stringResource(R.string.gagal_muat),
    retryAction: () -> Unit,
    modifier: Modifier = Modifier,
    actionHint: String = "Pastikan server lokal aktif dan HP terhubung, lalu ketuk tombol Coba Lagi di bawah."
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(FanaTheme.spacing.xl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(FanaTheme.colors.dangerContainer, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = FanaTheme.colors.danger,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(FanaTheme.spacing.md))
        Text(
            text = pesan,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = actionHint,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = FanaTheme.spacing.md)
        )
        Button(
            onClick = retryAction,
            shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
            modifier = Modifier.defaultMinSize(minHeight = FanaTheme.spacing.minTouchTarget)
        ) {
            Text(stringResource(R.string.retry), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun SearchBarField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            AnimatedVisibility(visible = query.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(FanaTheme.spacing.minTouchTarget)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Hapus kata pencarian")
                }
            }
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = FanaTheme.colors.outlineSubtle
        )
    )
}

@Composable
fun ErrorBanner(
    message: String,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val semantic = FanaTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = semantic.dangerContainer,
        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
        border = BorderStroke(1.dp, semantic.danger.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = FanaTheme.spacing.sm, vertical = FanaTheme.spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = semantic.danger,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                color = semantic.danger,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            if (onDismiss != null) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = FanaTheme.spacing.minTouchTarget)
                ) {
                    Text("Tutup", color = semantic.danger, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SuccessBanner(
    message: String,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val semantic = FanaTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = semantic.successContainer,
        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
        border = BorderStroke(1.dp, semantic.success.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = FanaTheme.spacing.sm, vertical = FanaTheme.spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.CheckCircleOutline,
                contentDescription = null,
                tint = semantic.success,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                color = semantic.success,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            if (onDismiss != null) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = FanaTheme.spacing.minTouchTarget)
                ) {
                    Text("Tutup", color = semantic.success, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, FanaTheme.colors.outlineSubtle),
        shape = RoundedCornerShape(FanaTheme.spacing.cardRadius)
    ) {
        Column(modifier = Modifier.padding(FanaTheme.spacing.md)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.tabular(),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ActionChipButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .defaultMinSize(minHeight = FanaTheme.spacing.minTouchTarget)
            .pressScale(interactionSource),
        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
        contentPadding = PaddingValues(horizontal = FanaTheme.spacing.sm, vertical = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = tint)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String = stringResource(R.string.perhatian),
    message: String = stringResource(R.string.tanya_hapus),
    confirmText: String = stringResource(R.string.ya),
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        },
        text = {
            Text(message, style = MaterialTheme.typography.bodyLarge)
        },
        confirmButton = {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onConfirm()
                },
                shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                modifier = Modifier.defaultMinSize(minHeight = FanaTheme.spacing.minTouchTarget),
                colors = ButtonDefaults.buttonColors(containerColor = FanaTheme.colors.danger)
            ) {
                Text(confirmText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                modifier = Modifier.defaultMinSize(minHeight = FanaTheme.spacing.minTouchTarget)
            ) {
                Text(stringResource(R.string.tidak))
            }
        }
    )
}

@Composable
fun EmptyStateBox(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = FanaTheme.spacing.xs),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, FanaTheme.colors.outlineSubtle),
        shape = RoundedCornerShape(FanaTheme.spacing.cardRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FanaTheme.spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(FanaTheme.colors.surfaceSubtle, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(FanaTheme.spacing.sm))
            }
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ReceiptPdfDialog(
    transaksi: DataDetailTransaksi,
    onOpenPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusBadge(text = "Penjualan Berhasil", tone = StatusTone.SUCCESS)
                Text(
                    text = "Nomor Nota: ${transaksi.kodeTransaksi}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(FanaTheme.spacing.xs)) {
                Text("Cara Bayar: ${transaksi.metodeBayar}", style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider(color = FanaTheme.colors.outlineSubtle)
                transaksi.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${item.namaProduk} (${item.jumlah} ${item.satuan})", modifier = Modifier.weight(1f))
                        Text(
                            Formatters.formatRupiah(item.subtotal),
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                HorizontalDivider(color = FanaTheme.colors.outlineSubtle)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Belanja", fontWeight = FontWeight.Bold)
                    Text(
                        Formatters.formatRupiah(transaksi.totalHarga),
                        style = MaterialTheme.typography.titleSmall.tabular(),
                        fontWeight = FontWeight.Bold
                    )
                }
                if (transaksi.jumlahBayar != null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Uang Diterima")
                        Text(
                            Formatters.formatRupiah(transaksi.jumlahBayar),
                            style = MaterialTheme.typography.bodyMedium.tabular()
                        )
                    }
                }
                if (transaksi.kembalian != null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Uang Kembali", fontWeight = FontWeight.Bold)
                        Text(
                            Formatters.formatRupiah(transaksi.kembalian),
                            style = MaterialTheme.typography.titleSmall.tabular(),
                            color = FanaTheme.colors.success,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(FanaTheme.spacing.xs))
                Button(
                    onClick = onOpenPdf,
                    shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = FanaTheme.spacing.minTouchTarget)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buka Nota PDF")
                }
                OutlinedButton(
                    onClick = onSharePdf,
                    shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = FanaTheme.spacing.minTouchTarget)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Kirim / Bagikan Nota")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                modifier = Modifier.defaultMinSize(minHeight = FanaTheme.spacing.minTouchTarget)
            ) {
                Text("Selesai")
            }
        }
    )
}
