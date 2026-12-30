package com.example.garansiku.ui.kategori

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.garansiku.data.Kategori
import com.example.garansiku.ui.PenyediaViewModel
import com.example.garansiku.ui.components.AppTopBar
import com.example.garansiku.ui.components.ErrorBox
import com.example.garansiku.ui.components.KonfirmasiDialog
import com.example.garansiku.ui.components.KosongBox
import com.example.garansiku.ui.components.LoadingBox

@Composable
fun KategoriScreen(viewModel: KategoriViewModel = viewModel(factory = PenyediaViewModel.Factory)) {
    val state by viewModel.state.collectAsState()
    var hapus by remember { mutableStateOf<Kategori?>(null) }

    LaunchedEffect(Unit) { viewModel.muat() }

    Scaffold(
        topBar = { AppTopBar("Kategori Produk") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::bukaTambah,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah") }
            )
        }
    ) { padding ->
        when {
            state.loading -> LoadingBox(Modifier.padding(padding))
            state.error != null -> ErrorBox(
                message = state.error.orEmpty(),
                onRetry = { viewModel.muat() },
                modifier = Modifier.padding(padding)
            )
            state.daftar.isEmpty() -> KosongBox("Belum ada kategori.", modifier = Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.daftar) { kategori ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(kategori.namaKategori, style = MaterialTheme.typography.titleSmall)
                                if (!kategori.deskripsi.isNullOrBlank()) {
                                    Text(
                                        kategori.deskripsi,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "${kategori.jumlahProduk ?: 0} produk",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(onClick = { viewModel.bukaUbah(kategori) }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Ubah kategori")
                            }
                            IconButton(onClick = { hapus = kategori }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Hapus kategori",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.dialogTerbuka) {
        AlertDialog(
            onDismissRequest = viewModel::tutupDialog,
            title = { Text(if (state.editId == 0L) "Tambah Kategori" else "Ubah Kategori") },
            text = {
                Column {
                    OutlinedTextField(
                        value = state.nama,
                        onValueChange = viewModel::ubahNama,
                        label = { Text("Nama kategori") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.deskripsi,
                        onValueChange = viewModel::ubahDeskripsi,
                        label = { Text("Deskripsi (opsional)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.pesanDialog != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            state.pesanDialog.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::simpan, enabled = !state.menyimpan) {
                    Text(if (state.menyimpan) "Menyimpan..." else "Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::tutupDialog) { Text("Batal") }
            }
        )
    }

    val kategoriHapus = hapus
    if (kategoriHapus != null) {
        KonfirmasiDialog(
            judul = "Hapus kategori",
            pesan = "Kategori ${kategoriHapus.namaKategori} akan dihapus.",
            tombolYa = "Hapus",
            onConfirm = {
                viewModel.hapus(kategoriHapus.id)
                hapus = null
            },
            onDismiss = { hapus = null }
        )
    }
}
