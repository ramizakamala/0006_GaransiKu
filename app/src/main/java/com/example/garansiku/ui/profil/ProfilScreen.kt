package com.example.garansiku.ui.profil

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.garansiku.data.JenisBerkas
import com.example.garansiku.data.PenyimpananBerkas
import com.example.garansiku.ui.PenyediaViewModel
import com.example.garansiku.ui.components.AppTopBar
import com.example.garansiku.ui.components.ErrorBox
import com.example.garansiku.ui.components.InfoBaris
import com.example.garansiku.ui.components.IsianBerkas
import com.example.garansiku.ui.components.KonfirmasiDialog
import com.example.garansiku.ui.components.LoadingBox
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProfilScreen(viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var konfirmasiKeluar by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sedangSalin by remember { mutableStateOf(false) }
    var galatBerkas by remember { mutableStateOf<String?>(null) }

    val pemilihFoto = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            sedangSalin = true
            galatBerkas = null
            scope.launch {
                val hasil = withContext(Dispatchers.IO) {
                    PenyimpananBerkas.salin(context, JenisBerkas.PROFIL, state.akun?.id ?: 0L, uri)
                }
                sedangSalin = false
                if (hasil.pesan != null) {
                    galatBerkas = hasil.pesan
                } else {
                    viewModel.ubahFoto(hasil.pathBerkas)
                }
            }
        }
    }

    LaunchedEffect(Unit) { viewModel.muat() }
    LaunchedEffect(state.pesan) {
        val pesan = state.pesan
        if (pesan != null) {
            snackbar.showSnackbar(pesan)
            viewModel.bersihkanPesan()
        }
    }

    Scaffold(
        topBar = { AppTopBar("Profil") },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val akun = state.akun
        when {
            state.loading -> LoadingBox(Modifier.padding(padding))
            akun == null -> ErrorBox(
                message = state.error ?: "Profil tidak dapat dimuat.",
                onRetry = { viewModel.muat() },
                modifier = Modifier.padding(padding)
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.foto.isNotBlank() &&
                                PenyimpananBerkas.ada(context, JenisBerkas.PROFIL, state.foto)
                            ) {
                                AsyncImage(
                                    model = PenyimpananBerkas.berkas(
                                        context,
                                        JenisBerkas.PROFIL,
                                        state.foto
                                    ),
                                    contentDescription = "Foto profil",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = akun.nama.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(akun.nama, style = MaterialTheme.typography.titleMedium)
                        Text(
                            akun.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        InfoBaris("Peran", if (akun.role == "admin") "Administrator" else "Pengguna")
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text("Ubah data profil", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.nama,
                    onValueChange = viewModel::ubahNama,
                    label = { Text("Nama") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                IsianBerkas(
                    label = "Foto profil (opsional)",
                    namaBerkas = state.foto,
                    keterangan = "JPG atau PNG, maksimal 5 MB.",
                    sedangSalin = sedangSalin,
                    galat = galatBerkas,
                    onPilih = { pemilihFoto.launch(arrayOf("image/*")) }
                )

                if (state.error != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        state.error.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.height(20.dp))
                RowTombol(
                    menyimpan = state.menyimpan,
                    onSimpan = { viewModel.simpan() },
                    onKeluar = { konfirmasiKeluar = true }
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (konfirmasiKeluar) {
        KonfirmasiDialog(
            judul = "Keluar aplikasi",
            pesan = "Sesi Anda akan diakhiri dan perlu masuk kembali.",
            tombolYa = "Keluar",
            onConfirm = {
                konfirmasiKeluar = false
                viewModel.keluar()
            },
            onDismiss = { konfirmasiKeluar = false }
        )
    }
}

@Composable
private fun RowTombol(menyimpan: Boolean, onSimpan: () -> Unit, onKeluar: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onSimpan,
            enabled = !menyimpan,
            modifier = Modifier.weight(1f)
        ) {
            Text(if (menyimpan) "Menyimpan..." else "Simpan")
        }
        OutlinedButton(onClick = onKeluar, modifier = Modifier.weight(1f)) {
            Text("Keluar", color = Color(0xFFB3261E))
        }
    }
}
