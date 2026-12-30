package com.example.garansiku.ui.beranda

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.garansiku.data.Produk
import com.example.garansiku.ui.PenyediaViewModel
import com.example.garansiku.ui.components.AppTopBar
import com.example.garansiku.ui.components.ErrorBox
import com.example.garansiku.ui.components.LoadingBox
import com.example.garansiku.ui.components.StatusGaransiBadge
import com.example.garansiku.ui.components.formatTanggal

@Composable
fun BerandaScreen(
    role: String,
    onBukaProduk: () -> Unit,
    onDetailProduk: (Long) -> Unit,
    onBukaRiwayat: () -> Unit,
    onBukaKategori: () -> Unit,
    onBukaAkun: () -> Unit,
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(role) { viewModel.muat(role) }

    Scaffold(topBar = { AppTopBar("Beranda") }) { padding ->
        when {
            state.loading -> LoadingBox(Modifier.padding(padding))
            state.error != null -> ErrorBox(
                message = state.error.orEmpty(),
                onRetry = { viewModel.muat(role) },
                modifier = Modifier.padding(padding)
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { KartuSapaan(state) }
                if (role == "admin") {
                    item { RingkasanAdmin(state, onBukaKategori, onBukaAkun) }
                } else {
                    item { RingkasanPengguna(state) }
                    if (state.daftarSegera.isNotEmpty()) {
                        item {
                            Text(
                                "Garansi segera berakhir",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        items(state.daftarSegera) { produk ->
                            BarisSegera(produk) { onDetailProduk(produk.id) }
                        }
                    }
                    item { PintasanPengguna(onBukaProduk, onBukaRiwayat) }
                }
            }
        }
    }
}

@Composable
private fun KartuSapaan(state: BerandaState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (state.nama.isBlank()) "Selamat datang" else "Halo, ${state.nama}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (state.role == "admin") "Masuk sebagai administrator" else "Masuk sebagai pengguna",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RingkasanPengguna(state: BerandaState) {
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KartuAngka("Total", state.totalProduk, Modifier.weight(1f))
            KartuAngka("Aktif", state.produkAktif, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KartuAngka("Segera", state.produkSegera, Modifier.weight(1f))
            KartuAngka("Berakhir", state.produkBerakhir, Modifier.weight(1f))
        }
    }
}

@Composable
private fun KartuAngka(label: String, angka: Int, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(angka.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RingkasanAdmin(state: BerandaState, onKategori: () -> Unit, onAkun: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KartuAngka("Kategori", state.jumlahKategori, Modifier.weight(1f))
            KartuAngka("Akun", state.jumlahAkun, Modifier.weight(1f))
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Pengelolaan data induk", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Kategori produk dan akun pengguna dikelola dari menu berikut.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onKategori, modifier = Modifier.weight(1f)) {
                        Text("Kategori")
                    }
                    OutlinedButton(onClick = onAkun, modifier = Modifier.weight(1f)) {
                        Text("Akun")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Produk, dokumen, dan riwayat servis merupakan data milik pengguna.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BarisSegera(produk: Produk, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(produk.namaProduk, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(2.dp))
                Text(
                    "Berakhir ${formatTanggal(produk.tanggalBerakhirGaransi)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            StatusGaransiBadge(produk.statusGaransi)
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PintasanPengguna(onProduk: () -> Unit, onRiwayat: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Pintasan", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onProduk, modifier = Modifier.weight(1f)) {
                    Text("Daftar produk")
                }
                OutlinedButton(onClick = onRiwayat, modifier = Modifier.weight(1f)) {
                    Text("Riwayat servis")
                }
            }
        }
    }
}
