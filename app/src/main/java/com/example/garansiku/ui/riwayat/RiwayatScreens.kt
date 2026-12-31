package com.example.garansiku.ui.riwayat

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import com.example.garansiku.data.JenisBerkas
import com.example.garansiku.data.PenyimpananBerkas
import com.example.garansiku.data.RiwayatServis
import com.example.garansiku.ui.PenyediaViewModel
import com.example.garansiku.ui.components.AppTopBar
import com.example.garansiku.ui.components.ErrorBox
import com.example.garansiku.ui.components.KonfirmasiDialog
import com.example.garansiku.ui.components.KosongBox
import com.example.garansiku.ui.components.Lencana
import com.example.garansiku.ui.components.IsianBerkas
import com.example.garansiku.ui.components.LoadingBox
import com.example.garansiku.ui.components.PilihanDropdown
import com.example.garansiku.ui.components.formatTanggal
import com.example.garansiku.ui.components.labelStatusServis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RiwayatScreen(
    onTambah: () -> Unit,
    onUbah: (Long, Long) -> Unit,
    viewModel: RiwayatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.state.collectAsState()
    var hapusId by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) { viewModel.muat() }

    Scaffold(
        topBar = { AppTopBar("Riwayat Servis") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onTambah,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Catat servis") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::ubahQuery,
                placeholder = { Text("Cari keluhan atau tempat servis") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.muat() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.status == "",
                    onClick = { viewModel.ubahStatus("") },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = state.status == "proses",
                    onClick = { viewModel.ubahStatus("proses") },
                    label = { Text("Dalam proses") }
                )
                FilterChip(
                    selected = state.status == "selesai",
                    onClick = { viewModel.ubahStatus("selesai") },
                    label = { Text("Selesai") }
                )
            }

            when {
                state.loading -> LoadingBox()
                state.error != null -> ErrorBox(
                    message = state.error.orEmpty(),
                    onRetry = { viewModel.muat() }
                )
                state.daftar.isEmpty() -> KosongBox("Belum ada riwayat servis.")
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.daftar) { riwayat ->
                        KartuRiwayatGlobal(
                            riwayat = riwayat,
                            namaProduk = state.namaProduk[riwayat.produkId] ?: "Produk",
                            onUbah = { onUbah(riwayat.id, riwayat.produkId) },
                            onHapus = { hapusId = riwayat.id }
                        )
                    }
                }
            }
        }
    }

    if (hapusId != 0L) {
        KonfirmasiDialog(
            judul = "Hapus riwayat servis",
            pesan = "Catatan servis ini akan dihapus.",
            tombolYa = "Hapus",
            onConfirm = {
                viewModel.hapus(hapusId)
                hapusId = 0L
            },
            onDismiss = { hapusId = 0L }
        )
    }
}

@Composable
private fun KartuRiwayatGlobal(
    riwayat: RiwayatServis,
    namaProduk: String,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(namaProduk, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${formatTanggal(riwayat.tanggalServis)} • ${riwayat.tempatServis}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Lencana(
                    teks = labelStatusServis(riwayat.status),
                    warna = if (riwayat.status == "selesai") Color(0xFF00695C) else Color(0xFFEF6C00)
                )
                IconButton(onClick = onUbah) {
                    Icon(Icons.Filled.Edit, contentDescription = "Ubah riwayat")
                }
                IconButton(onClick = onHapus) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus riwayat", tint = MaterialTheme.colorScheme.error)
                }
            }
            Text(riwayat.keluhan, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatFormScreen(
    riwayatId: Long,
    produkId: Long,
    onSelesai: () -> Unit,
    viewModel: RiwayatFormViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sedangSalin by remember { mutableStateOf(false) }
    var galatBerkas by remember { mutableStateOf<String?>(null) }
    var bukaTanggal by remember { mutableStateOf(false) }

    val pemilihFoto = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            sedangSalin = true
            galatBerkas = null
            scope.launch {
                val hasil = withContext(Dispatchers.IO) {
                    PenyimpananBerkas.salin(context, JenisBerkas.SERVIS, riwayatId, uri)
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

    LaunchedEffect(riwayatId, produkId) { viewModel.muat(riwayatId, produkId) }
    LaunchedEffect(state.selesai) { if (state.selesai) onSelesai() }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (riwayatId == 0L) "Catat Servis" else "Ubah Riwayat Servis",
                onBack = onSelesai
            )
        }
    ) { padding ->
        if (state.loading) {
            LoadingBox(Modifier.padding(padding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            PilihanDropdown(
                label = "Produk",
                pilihan = state.produk.map { it.id.toString() to it.namaProduk },
                nilai = if (state.produkId == 0L) "" else state.produkId.toString(),
                onPilih = { viewModel.ubahProduk(it.toLong()) }
            )
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = if (state.tanggal.isBlank()) "" else formatTanggal(state.tanggal),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal servis") },
                    placeholder = { Text("Ketuk untuk memilih tanggal") },
                    trailingIcon = {
                        Icon(Icons.Filled.DateRange, contentDescription = "Pilih tanggal")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { bukaTanggal = true }
                )
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.tempat,
                onValueChange = viewModel::ubahTempat,
                label = { Text("Tempat servis") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.keluhan,
                onValueChange = viewModel::ubahKeluhan,
                label = { Text("Keluhan") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.tindakan,
                onValueChange = viewModel::ubahTindakan,
                label = { Text("Tindakan (opsional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            PilihanDropdown(
                label = "Status servis",
                pilihan = listOf("proses" to "Dalam Proses", "selesai" to "Selesai"),
                nilai = state.status,
                onPilih = { viewModel.ubahStatus(it) }
            )
            Spacer(Modifier.height(12.dp))
            IsianBerkas(
                label = "Foto bukti servis (opsional)",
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
            Button(
                onClick = { viewModel.simpan() },
                enabled = !state.menyimpan,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.menyimpan) "Menyimpan..." else "Simpan")
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (bukaTanggal) {
        val tanggalAwal = state.tanggal
            .takeIf { it.isNotBlank() }
            ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?.atStartOfDay(ZoneOffset.UTC)
            ?.toInstant()
            ?.toEpochMilli()
        val pemilihTanggal = rememberDatePickerState(initialSelectedDateMillis = tanggalAwal)
        DatePickerDialog(
            onDismissRequest = { bukaTanggal = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pemilihTanggal.selectedDateMillis?.let { milis ->
                            val dipilih = Instant.ofEpochMilli(milis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()
                            viewModel.ubahTanggal(dipilih)
                        }
                        bukaTanggal = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { bukaTanggal = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = pemilihTanggal)
        }
    }
}
