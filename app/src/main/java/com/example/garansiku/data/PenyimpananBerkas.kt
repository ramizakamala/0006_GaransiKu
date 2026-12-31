package com.example.garansiku.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

enum class JenisBerkas(val folder: String, val awalan: String, val izinkanPdf: Boolean) {
    DOKUMEN("dokumen", "dok_", true),
    PRODUK("produk", "foto_produk_", false),
    SERVIS("servis", "foto_servis_", false),
    PROFIL("profil", "foto_profil_", false)
}

data class HasilSalin(
    val namaBerkas: String = "",
    val pathBerkas: String = "",
    val pesan: String? = null
)

object PenyimpananBerkas {

    private const val batasUkuran = 5L * 1024L * 1024L

    fun salin(context: Context, jenis: JenisBerkas, penanda: Long, uri: Uri): HasilSalin {
        val ekstensi = when (context.contentResolver.getType(uri)) {
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "application/pdf" -> "pdf"
            else -> return HasilSalin(pesan = "Jenis berkas tidak didukung.")
        }

        if (ekstensi == "pdf" && !jenis.izinkanPdf) {
            return HasilSalin(pesan = "Berkas harus berupa gambar JPG atau PNG.")
        }

        val folder = File(context.filesDir, jenis.folder)
        if (!folder.exists() && !folder.mkdirs()) {
            return HasilSalin(pesan = "Penyimpanan internal aplikasi tidak dapat digunakan.")
        }

        val namaSimpan = "${jenis.awalan}${penanda}_${System.currentTimeMillis()}.$ekstensi"
        val tujuan = File(folder, namaSimpan)
        var jumlah = 0L

        try {
            val masuk = context.contentResolver.openInputStream(uri)
                ?: return HasilSalin(pesan = "Berkas tidak dapat dibuka.")

            masuk.use { aliran ->
                tujuan.outputStream().use { keluar ->
                    val penyangga = ByteArray(8192)
                    while (true) {
                        val baca = aliran.read(penyangga)
                        if (baca <= 0) break
                        jumlah += baca
                        if (jumlah > batasUkuran) {
                            keluar.flush()
                            tujuan.delete()
                            return HasilSalin(pesan = "Ukuran berkas melebihi batas 5 MB.")
                        }
                        keluar.write(penyangga, 0, baca)
                    }
                }
            }
        } catch (e: Exception) {
            tujuan.delete()
            return HasilSalin(pesan = "Berkas gagal disalin ke penyimpanan aplikasi.")
        }

        val nama = namaTampilan(context, uri).ifBlank { namaSimpan }
        return HasilSalin(namaBerkas = nama.take(150), pathBerkas = namaSimpan)
    }

    fun namaTampilan(context: Context, uri: Uri): String {
        var hasil = ""
        try {
            val kursor = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )
            kursor?.use {
                if (it.moveToFirst()) {
                    val kolom = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (kolom >= 0) hasil = it.getString(kolom).orEmpty()
                }
            }
        } catch (e: Exception) {
            hasil = ""
        }
        return hasil
    }

    fun berkas(context: Context, jenis: JenisBerkas, namaBerkas: String): File =
        File(File(context.filesDir, jenis.folder), namaBerkas)

    fun ada(context: Context, jenis: JenisBerkas, namaBerkas: String): Boolean =
        namaBerkas.isNotBlank() && berkas(context, jenis, namaBerkas).exists()

    fun hapus(context: Context, jenis: JenisBerkas, namaBerkas: String) {
        if (namaBerkas.isBlank()) return
        val berkas = berkas(context, jenis, namaBerkas)
        if (berkas.exists()) berkas.delete()
    }
}
