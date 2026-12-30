package com.fana06.fanapos.view

import android.util.Patterns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.fana06.fanapos.R
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.view.route.DestinasiRegister
import com.fana06.fanapos.viewmodel.AuthViewModel
import com.fana06.fanapos.viewmodel.StatusSesiAuth
import kotlinx.coroutines.launch

@Composable
fun HalamanLogin(
    viewModel: AuthViewModel,
    @Suppress("UNUSED_PARAMETER") statusSesi: StatusSesiAuth,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var passwordVisible by remember { mutableStateOf(false) }
    val detail = viewModel.uiStateLogin.detailLogin
    val emailFormatInvalid = detail.email.isNotBlank() &&
        !Patterns.EMAIL_ADDRESS.matcher(detail.email.trim()).matches()
    val loginInteraction = remember { MutableInteractionSource() }
    val spacing = FanaTheme.spacing
    val semantic = FanaTheme.colors

    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = semantic.surfaceSubtle,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = Color.Transparent
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.xl, vertical = spacing.lg),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
                Spacer(modifier = Modifier.height(spacing.xs))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PointOfSale,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "FanaPOS",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Kasir & pembukuan toko simpel",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Masuk ke Toko",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Gunakan akun email yang sudah terdaftar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(visible = viewModel.pesanError != null) {
                    viewModel.pesanError?.let {
                        ErrorBanner(message = it, onDismiss = viewModel::clearPesan)
                    }
                }

                AnimatedVisibility(visible = viewModel.pesanSukses != null) {
                    viewModel.pesanSukses?.let {
                        SuccessBanner(message = it, onDismiss = viewModel::clearPesan)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    OutlinedTextField(
                        value = detail.email,
                        onValueChange = { viewModel.updateLoginState(detail.copy(email = it)) },
                        label = { Text("Alamat Email") },
                        placeholder = { Text("owner@fanapos.local") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        isError = emailFormatInvalid,
                        supportingText = if (emailFormatInvalid) {
                            { Text("Masukkan format email yang benar, contoh: nama@toko.com") }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(spacing.pillRadius),
                        colors = inputColors,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = detail.password,
                        onValueChange = { viewModel.updateLoginState(detail.copy(password = it)) },
                        label = { Text("Kata Sandi") },
                        placeholder = { Text("Masukkan kata sandi") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.size(spacing.minTouchTarget)
                            ) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) "Sembunyikan sandi" else "Lihat sandi"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(spacing.pillRadius),
                        colors = inputColors,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                if (viewModel.login()) {
                                    onLoginSuccess()
                                }
                            }
                        },
                        enabled = !viewModel.isLoading,
                        interactionSource = loginInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = spacing.primaryButtonHeight)
                            .pressScale(loginInteraction),
                        shape = RoundedCornerShape(spacing.pillRadius)
                    ) {
                        if (viewModel.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = "Masuk",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            viewModel.clearPesan()
                            onNavigateToRegister()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = spacing.minTouchTarget)
                    ) {
                        Text(
                            text = "Daftar Akun Toko Baru",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HalamanRegister(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var passwordVisible by remember { mutableStateOf(false) }
    val detail = viewModel.uiStateRegister.detailRegister
    val registerInteraction = remember { MutableInteractionSource() }
    val spacing = FanaTheme.spacing
    val semantic = FanaTheme.colors

    val namaErr = detail.namaLengkap.isNotBlank() && detail.namaLengkap.trim().length < 2
    val usahaErr = detail.namaUsaha.isNotBlank() && detail.namaUsaha.trim().length < 2
    val emailErr = detail.email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(detail.email.trim()).matches()
    val ownerEmailErr = detail.role == "Kasir" && detail.ownerEmail.isNotBlank() &&
        !Patterns.EMAIL_ADDRESS.matcher(detail.ownerEmail.trim()).matches()
    val passErr = detail.password.isNotBlank() && detail.password.length < 6
    val confirmErr = detail.konfirmasiPassword.isNotBlank() && detail.konfirmasiPassword != detail.password

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiRegister.titleRes),
                canNavigateBack = true,
                navigateUp = {
                    viewModel.clearPesan()
                    onNavigateBack()
                }
            )
        },
        bottomBar = {
            ThumbZoneBottomBar {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            if (viewModel.register()) {
                                onNavigateBack()
                            }
                        }
                    },
                    enabled = !viewModel.isLoading,
                    interactionSource = registerInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = spacing.primaryButtonHeight)
                        .pressScale(registerInteraction),
                    shape = RoundedCornerShape(spacing.pillRadius)
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            "Simpan & Daftar",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            SectionHeader(
                title = "Buat Akun Toko Baru",
                subtitle = "Isi data singkat di bawah untuk mulai mencatat penjualan usaha Anda"
            )

            AnimatedVisibility(visible = viewModel.pesanError != null) {
                viewModel.pesanError?.let {
                    ErrorBanner(message = it, onDismiss = viewModel::clearPesan)
                }
            }

            Card(
                shape = RoundedCornerShape(spacing.cardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, semantic.outlineSubtle),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Text("Daftar Sebagai:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(spacing.xxs)
                    ) {
                        listOf("Pemilik UMKM", "Kasir").forEach { roleOption ->
                            FilterChip(
                                selected = detail.role == roleOption,
                                onClick = { viewModel.updateRegisterState(detail.copy(role = roleOption)) },
                                label = { Text(roleOption) },
                                modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = detail.namaLengkap,
                        onValueChange = { viewModel.updateRegisterState(detail.copy(namaLengkap = it)) },
                        label = { Text("Nama Lengkap *") },
                        placeholder = { Text("Contoh: Pak Budi") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        isError = namaErr,
                        supportingText = if (namaErr) {
                            { Text("Ketik nama lengkap minimal 2 huruf") }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = detail.namaUsaha,
                        onValueChange = { viewModel.updateRegisterState(detail.copy(namaUsaha = it)) },
                        label = { Text("Nama Toko / Warung *") },
                        placeholder = { Text("Contoh: Warung Berkah") },
                        leadingIcon = { Icon(Icons.Default.Store, contentDescription = null) },
                        isError = usahaErr,
                        supportingText = if (usahaErr) {
                            { Text("Ketik nama toko minimal 2 huruf") }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )

                    AnimatedVisibility(visible = detail.role == "Kasir") {
                        OutlinedTextField(
                            value = detail.ownerEmail,
                            onValueChange = { viewModel.updateRegisterState(detail.copy(ownerEmail = it)) },
                            label = { Text("Email Pemilik UMKM *") },
                            placeholder = { Text("Email akun pemilik toko") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            isError = ownerEmailErr,
                            supportingText = if (ownerEmailErr) {
                                { Text("Masukkan email pemilik toko yang sudah terdaftar") }
                            } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            shape = RoundedCornerShape(spacing.pillRadius),
                            textStyle = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = detail.email,
                        onValueChange = { viewModel.updateRegisterState(detail.copy(email = it)) },
                        label = { Text("Alamat Email *") },
                        placeholder = { Text("Contoh: budi@gmail.com") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        isError = emailErr,
                        supportingText = if (emailErr) {
                            { Text("Masukkan format email yang benar, contoh: nama@toko.com") }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = detail.password,
                        onValueChange = { viewModel.updateRegisterState(detail.copy(password = it)) },
                        label = { Text("Kata Sandi (min. 6 karakter) *") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.size(spacing.minTouchTarget)
                            ) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) "Sembunyikan sandi" else "Lihat sandi"
                                )
                            }
                        },
                        isError = passErr,
                        supportingText = if (passErr) {
                            { Text("Masukkan kata sandi minimal 6 huruf atau angka") }
                        } else null,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = detail.konfirmasiPassword,
                        onValueChange = { viewModel.updateRegisterState(detail.copy(konfirmasiPassword = it)) },
                        label = { Text("Ulangi Kata Sandi *") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        isError = confirmErr,
                        supportingText = if (confirmErr) {
                            { Text("Ketik ulang kata sandi yang sama persis") }
                        } else null,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
