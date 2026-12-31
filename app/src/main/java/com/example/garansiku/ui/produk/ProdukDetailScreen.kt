package com.example.garansiku.ui.produk

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.garansiku.data.Dokumen
import com.example.garansiku.data.JenisBerkas
import com.example.garansiku.data.PenyimpananBerkas
import com.example.garansiku.data.RiwayatServis
import com.example.garansiku.ui.PenyediaViewModel
import com.example.garansiku.ui.components.AppTopBar
import com.example.garansiku.ui.components.ErrorBox
import com.example.garansiku.ui.components.InfoBaris
import com.example.garansiku.ui.components.JudulBagian
import com.example.garansiku.ui.components.KonfirmasiDialog
import com.example.garansiku.ui.components.Lencana
import com.example.garansiku.ui.components.LoadingBox
import com.example.garansiku.ui.components.PilihanDropdown
import com.example.garansiku.ui.components.StatusGaransiBadge
import com.example.garansiku.ui.components.formatTanggal
import com.example.garansiku.ui.components.labelJenisDokumen
import com.example.garansiku.ui.components.labelStatusServis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProdukDetailScreen(
    produkId: Long,
    onKembali: () -> Unit,
    onUbahProduk: (Long) -> Unit,
    onTambahRiwayat: (Long) -> Unit,
    onUbahRiwayat: (Long, Long) -> Unit,
    onBukaDokumen: (String, String) -> Unit,
    viewModel: ProdukDetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var formDokumen by remember { mutableStateOf(false) }
    var dokumenUbah by remember { mutableStateOf<Dokumen?>(null) }
    var konfirmasiHapusProduk by remember { mutableStateOf(false) }
    var hapusDokumenId by remember { mutableStateOf(0L) }
    var hapusRiwayatId by remember { mutableStateOf(0L) }

    LaunchedEffect(produkId) { viewModel.muat(produkId) }
    LaunchedEffect(state.terhapus) { if (state.terhapus) onKembali() }
    LaunchedEffect(state.pesan) {
        val pesan = state.pesan
        if (pesan != null) {
            snackbar.showSnackbar(pesan)
            viewModel.bersihkanPesan()
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = "Detail Produk", onBack = onKembali) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val produk = state.produk
        when {
            state.loading -> LoadingBox(Modifier.padding(padding))
            produk == null -> ErrorBox(
                message = state.error ?: "Produk tidak ditemukan.",
                onRetry = { viewModel.muat(produkId) },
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
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    produk.namaProduk,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    produk.kategori?.namaKategori ?: "Tanpa kategori",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            StatusGaransiBadge(produk.statusGaransi)
                        }
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(8.dp))
                        InfoBaris("Merek", produk.merek.orEmpty())
                        InfoBaris("Nomor seri", produk.nomorSeri.orEmpty())
                        InfoBaris("Tanggal pembelian", formatTanggal(produk.tanggalPembelian))
                        InfoBaris("Durasi garansi", "${produk.durasiGaransiBulan} bulan")
                        InfoBaris("Berakhir pada", formatTanggal(produk.tanggalBerakhirGaransi))
                        InfoBaris("Jumlah dokumen", (produk.jumlahDokumen ?: state.dokumen.size).toString())
                        InfoBaris("Riwayat servis", (produk.jumlahRiwayatServis ?: state.riwayat.size).toString())
                        if (!produk.catatan.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text("Catatan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(produk.catatan, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onUbahProduk(produk.id) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Ubah")
                    }
                    OutlinedButton(
                        onClick = { konfirmasiHapusProduk = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(6.dp))
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                }

                JudulBagian("Dokumen") {
                    TextButton(onClick = {
                        dokumenUbah = null
                        formDokumen = true
                    }) {
                        Text("Tambah")
                    }
                }
                OutlinedTextField(
                    value = state.kunciDokumen,
                    onValueChange = viewModel::cariDokumen,
                    placeholder = { Text("Cari nama atau jenis dokumen") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                if (state.dokumen.isEmpty()) {
                    Text(
                        if (state.kunciDokumen.isBlank()) "Belum ada dokumen garansi."
                        else "Dokumen tidak ditemukan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                state.dokumen.forEach { dokumen ->
                    KartuDokumen(
                        dokumen = dokumen,
                        onBuka = { onBukaDokumen(dokumen.namaBerkas, dokumen.pathBerkas) },
                        onUbah = {
                            dokumenUbah = dokumen
                            formDokumen = true
                        },
                        onHapus = { hapusDokumenId = dokumen.id }
                    )
                }

                JudulBagian("Riwayat Servis") {
                    TextButton(onClick = { onTambahRiwayat(produk.id) }) {
                        Text("Tambah")
                    }
                }
                if (state.riwayat.isEmpty()) {
                    Text(
                        "Belum ada riwayat servis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                state.riwayat.forEach { riwayat ->
                    KartuRiwayat(
                        riwayat = riwayat,
                        onUbah = { onUbahRiwayat(riwayat.id, produk.id) },
                        onHapus = { hapusRiwayatId = riwayat.id }
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (formDokumen) {
        DialogDokumen(
            produkId = produkId,
            dokumen = dokumenUbah,
            onSimpan = { jenis, nama, path, keterangan ->
                viewModel.simpanDokumen(dokumenUbah?.id ?: 0L, jenis, nama, path, keterangan)
                formDokumen = false
            },
            onTutup = { formDokumen = false }
        )
    }

    if (konfirmasiHapusProduk) {
        KonfirmasiDialog(
            judul = "Hapus produk",
            pesan = "Produk beserta dokumen dan riwayat servisnya akan dihapus.",
            tombolYa = "Hapus",
            onConfirm = {
                konfirmasiHapusProduk = false
                viewModel.hapusProduk()
            },
            onDismiss = { konfirmasiHapusProduk = false }
        )
    }

    if (hapusDokumenId != 0L) {
        KonfirmasiDialog(
            judul = "Hapus dokumen",
            pesan = "Dokumen ini akan dihapus dari produk.",
            tombolYa = "Hapus",
            onConfirm = {
                val dokumen = state.dokumen.firstOrNull { it.id == hapusDokumenId }
                viewModel.hapusDokumen(hapusDokumenId)
                if (dokumen != null) {
                    scope.launch(Dispatchers.IO) {
                        PenyimpananBerkas.hapus(context, JenisBerkas.DOKUMEN, dokumen.pathBerkas)
                    }
                }
                hapusDokumenId = 0L
            },
            onDismiss = { hapusDokumenId = 0L }
        )
    }

    if (hapusRiwayatId != 0L) {
        KonfirmasiDialog(
            judul = "Hapus riwayat servis",
            pesan = "Catatan servis ini akan dihapus.",
            tombolYa = "Hapus",
            onConfirm = {
                viewModel.hapusRiwayat(hapusRiwayatId)
                hapusRiwayatId = 0L
            },
            onDismiss = { hapusRiwayatId = 0L }
        )
    }
}

@Composable
private fun KartuDokumen(
    dokumen: Dokumen,
    onBuka: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable(onClick = onBuka)) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(dokumen.namaBerkas, style = MaterialTheme.typography.bodyMedium)
                Text(
                    labelJenisDokumen(dokumen.jenisDokumen),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!dokumen.keterangan.isNullOrBlank()) {
                    Text(dokumen.keterangan, style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    "Ketuk untuk membuka berkas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onUbah) {
                Icon(Icons.Filled.Edit, contentDescription = "Ubah dokumen")
            }
            IconButton(onClick = onHapus) {
                Icon(Icons.Filled.Delete, contentDescription = "Hapus dokumen", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun KartuRiwayat(riwayat: RiwayatServis, onUbah: () -> Unit, onHapus: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Column(modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(riwayat.tempatServis, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        formatTanggal(riwayat.tanggalServis),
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
            if (!riwayat.tindakan.isNullOrBlank()) {
                Text(
                    "Tindakan: ${riwayat.tindakan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DialogDokumen(
    produkId: Long,
    dokumen: Dokumen?,
    onSimpan: (String, String, String, String) -> Unit,
    onTutup: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pathAwal = dokumen?.pathBerkas.orEmpty()
    var jenis by remember { mutableStateOf(dokumen?.jenisDokumen ?: "nota") }
    var namaBerkas by remember { mutableStateOf(dokumen?.namaBerkas.orEmpty()) }
    var pathBerkas by remember { mutableStateOf(pathAwal) }
    var keterangan by remember { mutableStateOf(dokumen?.keterangan.orEmpty()) }
    var galat by remember { mutableStateOf<String?>(null) }
    var sedangSalin by remember { mutableStateOf(false) }

    fun batalkan() {
        val salinan = pathBerkas
        if (salinan.isNotBlank() && salinan != pathAwal) {
            scope.launch(Dispatchers.IO) {
                PenyimpananBerkas.hapus(context, JenisBerkas.DOKUMEN, salinan)
            }
        }
        onTutup()
    }

    val pemilih = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            sedangSalin = true
            galat = null
            scope.launch {
                val hasil = withContext(Dispatchers.IO) {
                    PenyimpananBerkas.salin(context, JenisBerkas.DOKUMEN, produkId, uri)
                }
                sedangSalin = false
                if (hasil.pesan != null) {
                    galat = hasil.pesan
                } else {
                    val lama = pathBerkas
                    if (lama.isNotBlank() && lama != pathAwal) {
                        withContext(Dispatchers.IO) {
                            PenyimpananBerkas.hapus(context, JenisBerkas.DOKUMEN, lama)
                        }
                    }
                    namaBerkas = hasil.namaBerkas
                    pathBerkas = hasil.pathBerkas
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = { batalkan() },
        title = { Text(if (dokumen == null) "Tambah Dokumen" else "Ubah Dokumen") },
        text = {
            Column {
                PilihanDropdown(
                    label = "Jenis dokumen",
                    pilihan = listOf(
                        "nota" to "Nota Pembelian",
                        "kartu_garansi" to "Kartu Garansi",
                        "sertifikat" to "Sertifikat",
                        "lainnya" to "Lainnya"
                    ),
                    nilai = jenis,
                    onPilih = { jenis = it }
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Berkas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (namaBerkas.isBlank()) "Belum ada berkas dipilih." else namaBerkas,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "JPG, PNG, atau PDF, maksimal 5 MB.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { pemilih.launch(arrayOf("image/*", "application/pdf")) },
                    enabled = !sedangSalin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (namaBerkas.isBlank()) "Pilih berkas" else "Ganti berkas")
                }
                if (sedangSalin) {
                    Spacer(Modifier.height(6.dp))
                    Text("Menyalin berkas...", style = MaterialTheme.typography.bodySmall)
                }
                if (galat != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        galat.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = keterangan,
                    onValueChange = { keterangan = it },
                    label = { Text("Keterangan (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSimpan(jenis, namaBerkas, pathBerkas, keterangan) },
                enabled = pathBerkas.isNotBlank() && !sedangSalin
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = { batalkan() }) { Text("Batal") }
        }
    )
}
