package com.example.garansiku.ui.produk

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.garansiku.data.JenisBerkas
import com.example.garansiku.data.PenyimpananBerkas
import com.example.garansiku.ui.components.AppTopBar
import com.example.garansiku.ui.components.KosongBox
import com.example.garansiku.ui.components.LoadingBox
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class IsiDokumen(
    val memuat: Boolean = true,
    val pesan: String? = null,
    val gambar: File? = null,
    val halaman: List<Bitmap> = emptyList()
)

@Composable
fun DokumenPenampilScreen(
    namaBerkas: String,
    pathBerkas: String,
    onKembali: () -> Unit
) {
    val context = LocalContext.current
    var isi by remember { mutableStateOf(IsiDokumen()) }
    var percobaan by remember { mutableIntStateOf(0) }

    LaunchedEffect(pathBerkas, percobaan) {
        isi = IsiDokumen()
        isi = withContext(Dispatchers.IO) {
            val berkas = PenyimpananBerkas.berkas(context, JenisBerkas.DOKUMEN, pathBerkas)
            when {
                !berkas.exists() -> IsiDokumen(
                    memuat = false,
                    pesan = "Berkas tidak lagi ditemukan pada penyimpanan perangkat."
                )
                pathBerkas.endsWith(".pdf", ignoreCase = true) -> {
                    val halaman = bacaHalamanPdf(berkas)
                    if (halaman.isEmpty()) {
                        IsiDokumen(memuat = false, pesan = "Berkas PDF tidak dapat dibaca.")
                    } else {
                        IsiDokumen(memuat = false, halaman = halaman)
                    }
                }
                else -> IsiDokumen(memuat = false, gambar = berkas)
            }
        }
    }

    Scaffold(topBar = { AppTopBar(title = namaBerkas, onBack = onKembali) }) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                isi.memuat -> LoadingBox()
                isi.pesan != null -> KosongBox(isi.pesan.orEmpty())
                isi.gambar != null -> AsyncImage(
                    model = isi.gambar,
                    contentDescription = namaBerkas,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxSize().padding(12.dp)
                )
                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(isi.halaman) { indeks, bitmap ->
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Halaman ${indeks + 1}",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth().padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun bacaHalamanPdf(berkas: File): List<Bitmap> {
    val hasil = mutableListOf<Bitmap>()
    try {
        val descriptor = ParcelFileDescriptor.open(berkas, ParcelFileDescriptor.MODE_READ_ONLY)
        PdfRenderer(descriptor).use { pdf ->
            for (nomor in 0 until pdf.pageCount) {
                pdf.openPage(nomor).use { halaman ->
                    val lebar = 1080
                    val tinggi = (lebar * halaman.height.toFloat() / halaman.width.toFloat())
                        .toInt()
                        .coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(lebar, tinggi, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(Color.WHITE)
                    halaman.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    hasil.add(bitmap)
                }
            }
        }
    } catch (e: Exception) {
        return emptyList()
    }
    return hasil
}
