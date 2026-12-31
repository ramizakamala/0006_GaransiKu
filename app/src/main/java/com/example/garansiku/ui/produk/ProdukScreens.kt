package com.example.garansiku.ui.produk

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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.garansiku.data.JenisBerkas
import com.example.garansiku.data.PenyimpananBerkas
import com.example.garansiku.data.Produk
import com.example.garansiku.ui.PenyediaViewModel
import com.example.garansiku.ui.components.AppTopBar
import com.example.garansiku.ui.components.ErrorBox
import com.example.garansiku.ui.components.KosongBox
import com.example.garansiku.ui.components.IsianBerkas
import com.example.garansiku.ui.components.LoadingBox
import com.example.garansiku.ui.components.PilihanDropdown
import com.example.garansiku.ui.components.StatusGaransiBadge
import com.example.garansiku.ui.components.formatTanggal

@Composable
fun ProdukScreen(
    onTambah: () -> Unit,
    onDetail: (Long) -> Unit,
    viewModel: ProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.muat() }

    Scaffold(
        topBar = { AppTopBar("Produk") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onTambah,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah") }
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
                placeholder = { Text("Cari nama, merek, atau nomor seri") },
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
                ChipFilter("Semua", "", state.status) { viewModel.ubahStatus(it) }
                ChipFilter("Aktif", "aktif", state.status) { viewModel.ubahStatus(it) }
                ChipFilter("Segera", "segera_berakhir", state.status) { viewModel.ubahStatus(it) }
                ChipFilter("Berakhir", "berakhir", state.status) { viewModel.ubahStatus(it) }
            }

            when {
                state.loading -> LoadingBox()
                state.error != null -> ErrorBox(
                    message = state.error.orEmpty(),
                    onRetry = { viewModel.muat() }
                )
                state.daftar.isEmpty() -> KosongBox(
                    if (state.query.isBlank() && state.status.isBlank()) {
                        "Belum ada produk. Tekan tombol Tambah untuk mencatat produk pertama."
                    } else {
                        "Belum ada produk yang sesuai."
                    }
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.daftar) { produk ->
                        KartuProduk(produk) { onDetail(produk.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipFilter(label: String, nilai: String, aktif: String, onPilih: (String) -> Unit) {
    FilterChip(
        selected = aktif == nilai,
        onClick = { onPilih(nilai) },
        label = { Text(label) }
    )
}

@Composable
fun KartuProduk(produk: Produk, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        produk.namaProduk,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        listOfNotNull(produk.merek, produk.kategori?.namaKategori)
                            .joinToString(" • ")
                            .ifBlank { "Tanpa kategori" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                StatusGaransiBadge(produk.statusGaransi)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Garansi sampai ${formatTanggal(produk.tanggalBerakhirGaransi)}",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "${produk.jumlahDokumen ?: 0} dokumen • ${produk.jumlahRiwayatServis ?: 0} riwayat servis",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukFormScreen(
    produkId: Long,
    onSelesai: () -> Unit,
    viewModel: ProdukFormViewModel = viewModel(factory = PenyediaViewModel.Factory)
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
                    PenyimpananBerkas.salin(context, JenisBerkas.PRODUK, produkId, uri)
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

    LaunchedEffect(produkId) { viewModel.muat(produkId) }
    LaunchedEffect(state.selesai) { if (state.selesai) onSelesai() }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (produkId == 0L) "Tambah Produk" else "Ubah Produk",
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
                label = "Kategori",
                pilihan = state.kategori.map { it.id.toString() to it.namaKategori },
                nilai = if (state.kategoriId == 0L) "" else state.kategoriId.toString(),
                onPilih = { viewModel.ubahKategori(it.toLong()) }
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.nama,
                onValueChange = viewModel::ubahNama,
                label = { Text("Nama produk") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.merek,
                onValueChange = viewModel::ubahMerek,
                label = { Text("Merek (opsional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.nomorSeri,
                onValueChange = viewModel::ubahNomorSeri,
                label = { Text("Nomor seri (opsional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = if (state.tanggal.isBlank()) "" else formatTanggal(state.tanggal),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal pembelian") },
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
                value = state.durasi,
                onValueChange = viewModel::ubahDurasi,
                label = { Text("Durasi garansi (bulan)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.catatan,
                onValueChange = viewModel::ubahCatatan,
                label = { Text("Catatan (opsional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            IsianBerkas(
                label = "Foto produk (opsional)",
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
