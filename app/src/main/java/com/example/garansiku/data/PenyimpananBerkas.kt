package com.example.garansiku.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

data class HasilSalin(
    val namaBerkas: String = "",
    val pathBerkas: String = "",
    val pesan: String? = null
)

object PenyimpananBerkas {

    private const val batasUkuran = 5L * 1024L * 1024L
    private const val folderDokumen = "dokumen"

    fun salinDokumen(context: Context, produkId: Long, uri: Uri): HasilSalin {
        val ekstensi = when (context.contentResolver.getType(uri)) {
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "application/pdf" -> "pdf"
            else -> return HasilSalin(pesan = "Berkas harus berupa gambar JPG, PNG, atau PDF.")
        }

        val folder = File(context.filesDir, folderDokumen)
        if (!folder.exists() && !folder.mkdirs()) {
            return HasilSalin(pesan = "Penyimpanan internal aplikasi tidak dapat digunakan.")
        }

        val namaSimpan = "dok_${produkId}_${System.currentTimeMillis()}.$ekstensi"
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

    fun berkasDokumen(context: Context, namaBerkas: String): File =
        File(File(context.filesDir, folderDokumen), namaBerkas)

    fun adaDokumen(context: Context, namaBerkas: String): Boolean =
        namaBerkas.isNotBlank() && berkasDokumen(context, namaBerkas).exists()

    fun hapusDokumen(context: Context, namaBerkas: String) {
        if (namaBerkas.isBlank()) return
        val berkas = berkasDokumen(context, namaBerkas)
        if (berkas.exists()) berkas.delete()
    }
}
