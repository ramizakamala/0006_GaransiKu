package com.example.garansiku.ui.nav

import android.net.Uri

object Rute {
    const val BERANDA = "beranda"
    const val PRODUK = "produk"
    const val PRODUK_DETAIL = "produk/{produkId}"
    const val PRODUK_FORM = "produk/form?produkId={produkId}"
    const val RIWAYAT = "riwayat"
    const val RIWAYAT_FORM = "riwayat/form?riwayatId={riwayatId}&produkId={produkId}"
    const val DOKUMEN = "dokumen?nama={nama}&path={path}"
    const val KATEGORI = "kategori"
    const val AKUN = "akun"
    const val PROFIL = "profil"

    val utamaPengguna = listOf(BERANDA, PRODUK, RIWAYAT, PROFIL)
    val utamaAdmin = listOf(BERANDA, KATEGORI, AKUN, PROFIL)

    fun detail(produkId: Long): String = "produk/$produkId"

    fun formProduk(produkId: Long = 0): String = "produk/form?produkId=$produkId"

    fun formRiwayat(riwayatId: Long = 0, produkId: Long = 0): String =
        "riwayat/form?riwayatId=$riwayatId&produkId=$produkId"

    fun dokumen(nama: String, path: String): String =
        "dokumen?nama=${Uri.encode(nama)}&path=${Uri.encode(path)}"
}
