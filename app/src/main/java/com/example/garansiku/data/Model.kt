package com.example.garansiku.data

data class DataResponse<T>(
    val message: String? = null,
    val data: T? = null
)

data class MessageResponse(
    val message: String? = null
)

data class Akun(
    val id: Long = 0,
    val nama: String = "",
    val email: String = "",
    val role: String = "pengguna",
    val fotoProfil: String? = null,
    val createdAt: String? = null
)

data class AuthPayload(
    val akun: Akun? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val tokenType: String? = null
)

data class RefreshPayload(
    val accessToken: String? = null,
    val tokenType: String? = null
)

data class Kategori(
    val id: Long = 0,
    val namaKategori: String = "",
    val deskripsi: String? = null,
    val jumlahProduk: Int? = null
)

data class Produk(
    val id: Long = 0,
    val akunId: Long? = null,
    val kategoriId: Long = 0,
    val namaProduk: String = "",
    val merek: String? = null,
    val nomorSeri: String? = null,
    val tanggalPembelian: String = "",
    val durasiGaransiBulan: Int = 0,
    val tanggalBerakhirGaransi: String = "",
    val catatan: String? = null,
    val fotoProduk: String? = null,
    val statusGaransi: String? = null,
    val kategori: Kategori? = null,
    val jumlahDokumen: Int? = null,
    val jumlahRiwayatServis: Int? = null,
    val dokumen: List<Dokumen>? = null,
    val riwayatServis: List<RiwayatServis>? = null
)

data class Dokumen(
    val id: Long = 0,
    val produkId: Long = 0,
    val jenisDokumen: String = "",
    val namaBerkas: String = "",
    val pathBerkas: String = "",
    val keterangan: String? = null
)

data class RiwayatServis(
    val id: Long = 0,
    val produkId: Long = 0,
    val tanggalServis: String = "",
    val tempatServis: String = "",
    val keluhan: String = "",
    val tindakan: String? = null,
    val status: String = "proses",
    val fotoBukti: String? = null
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val passwordConfirmation: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    val refreshToken: String
)

data class ProfilRequest(
    val nama: String? = null,
    val fotoProfil: String? = null
)

data class KategoriRequest(
    val namaKategori: String,
    val deskripsi: String? = null
)

data class ProdukRequest(
    val kategoriId: Long,
    val namaProduk: String,
    val merek: String? = null,
    val nomorSeri: String? = null,
    val tanggalPembelian: String,
    val durasiGaransiBulan: Int,
    val catatan: String? = null,
    val fotoProduk: String? = null
)

data class DokumenRequest(
    val produkId: Long? = null,
    val jenisDokumen: String,
    val namaBerkas: String,
    val pathBerkas: String,
    val keterangan: String? = null
)

data class DokumenUpdateRequest(
    val jenisDokumen: String,
    val namaBerkas: String,
    val pathBerkas: String,
    val keterangan: String? = null
)

data class RiwayatRequest(
    val produkId: Long? = null,
    val tanggalServis: String,
    val tempatServis: String,
    val keluhan: String,
    val tindakan: String? = null,
    val status: String,
    val fotoBukti: String? = null
)

data class RiwayatUpdateRequest(
    val tanggalServis: String,
    val tempatServis: String,
    val keluhan: String,
    val tindakan: String? = null,
    val status: String,
    val fotoBukti: String? = null
)

data class PeranRequest(
    val role: String
)
