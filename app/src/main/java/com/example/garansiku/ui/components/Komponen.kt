package com.example.garansiku.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(title: String, onBack: (() -> Unit)? = null) {
    CenterAlignedTopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
            }
        }
    )
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onRetry) { Text("Coba lagi") }
    }
}

@Composable
fun KosongBox(message: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(message, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun KonfirmasiDialog(
    judul: String,
    pesan: String,
    tombolYa: String = "Ya",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(judul) },
        text = { Text(pesan) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(tombolYa) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Tidak") } }
    )
}

@Composable
fun StatusGaransiBadge(status: String?) {
    val (label, warna) = when (status) {
        "aktif" -> "Aktif" to Color(0xFF00695C)
        "segera_berakhir" -> "Segera Berakhir" to Color(0xFFEF6C00)
        "berakhir" -> "Berakhir" to Color(0xFFC62828)
        else -> "-" to Color(0xFF616161)
    }
    Surface(color = warna.copy(alpha = 0.12f), shape = MaterialTheme.shapes.small) {
        Text(
            text = label,
            color = warna,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

fun formatTanggal(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    return try {
        val masuk = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso.substring(0, 10))
        if (masuk == null) iso else SimpleDateFormat("dd-MM-yyyy", Locale.US).format(masuk)
    } catch (e: Exception) {
        iso
    }
}

fun labelJenisDokumen(jenis: String?): String = when (jenis) {
    "nota" -> "Nota Pembelian"
    "kartu_garansi" -> "Kartu Garansi"
    "sertifikat" -> "Sertifikat"
    "lainnya" -> "Lainnya"
    else -> "-"
}

fun labelStatusServis(status: String?): String = when (status) {
    "proses" -> "Dalam Proses"
    "selesai" -> "Selesai"
    else -> "-"
}

@Composable
fun IsianBerkas(
    label: String,
    namaBerkas: String,
    keterangan: String,
    sedangSalin: Boolean,
    galat: String?,
    onPilih: () -> Unit
) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            if (namaBerkas.isBlank()) "Belum ada berkas dipilih." else namaBerkas,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            keterangan,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        OutlinedButton(
            onClick = onPilih,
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
                galat,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

val TanggalHariIni: String
    get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
