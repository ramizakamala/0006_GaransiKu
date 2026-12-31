package com.example.garansiku.ui.akun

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.garansiku.data.Akun
import com.example.garansiku.ui.PenyediaViewModel
import com.example.garansiku.ui.components.AppTopBar
import com.example.garansiku.ui.components.ErrorBox
import com.example.garansiku.ui.components.KonfirmasiDialog
import com.example.garansiku.ui.components.KosongBox
import com.example.garansiku.ui.components.Lencana
import com.example.garansiku.ui.components.LoadingBox
import com.example.garansiku.ui.components.formatTanggal

@Composable
fun AkunScreen(viewModel: AkunViewModel = viewModel(factory = PenyediaViewModel.Factory)) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var hapus by remember { mutableStateOf<Akun?>(null) }

    LaunchedEffect(Unit) { viewModel.muat() }
    LaunchedEffect(state.pesan) {
        val pesan = state.pesan
        if (pesan != null) {
            snackbar.showSnackbar(pesan)
            viewModel.bersihkanPesan()
        }
    }

    Scaffold(
        topBar = { AppTopBar("Pengelolaan Akun") },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::ubahQuery,
                    placeholder = { Text("Cari nama atau email") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { viewModel.muat() }),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = { viewModel.muat() }) { Text("Cari") }
            }

            when {
                state.loading -> LoadingBox()
                state.error != null -> ErrorBox(
                    message = state.error.orEmpty(),
                    onRetry = { viewModel.muat() }
                )
                state.daftar.isEmpty() -> KosongBox("Tidak ada akun yang sesuai.")
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.daftar) { akun ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(akun.nama, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            akun.email,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "Terdaftar ${formatTanggal(akun.createdAt)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Lencana(
                                        teks = if (akun.role == "admin") "Admin" else "Pengguna",
                                        warna = if (akun.role == "admin") Color(0xFF00695C) else Color(0xFF4F6F69)
                                    )
                                    IconButton(onClick = { hapus = akun }) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "Hapus akun",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                TextButton(onClick = { viewModel.ubahPeran(akun) }) {
                                    Text(
                                        if (akun.role == "admin") "Jadikan pengguna" else "Jadikan admin"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val akunHapus = hapus
    if (akunHapus != null) {
        KonfirmasiDialog(
            judul = "Hapus akun",
            pesan = "Akun ${akunHapus.nama} akan dihapus permanen.",
            tombolYa = "Hapus",
            onConfirm = {
                viewModel.hapus(akunHapus)
                hapus = null
            },
            onDismiss = { hapus = null }
        )
    }
}
