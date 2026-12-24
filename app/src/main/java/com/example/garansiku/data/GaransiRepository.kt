package com.example.garansiku.data

import com.google.gson.JsonParser
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

class GaransiRepository(
    private val tokenStore: TokenStore,
    private val api: ApiService
) {
    val loggedIn: Flow<Boolean> = tokenStore.loggedIn
    val role: Flow<String> = tokenStore.role

    suspend fun register(nama: String, email: String, password: String, konfirmasi: String): Result<Unit> =
        toResult(api.register(RegisterRequest(nama, email, password, konfirmasi))).map { }

    suspend fun login(email: String, password: String): Result<AuthPayload> {
        val hasil = toResult(api.login(LoginRequest(email, password)))
        hasil.onSuccess { payload ->
            val access = payload.accessToken
            val refresh = payload.refreshToken
            if (access != null && refresh != null) {
                val peran = payload.akun?.role ?: "pengguna"
                tokenStore.save(access, refresh, peran)
            }
        }
        return hasil
    }

    suspend fun logout(): Result<Unit> {
        val hasil = toResultPesan(api.logout())
        tokenStore.clear()
        return hasil
    }

    suspend fun profil(): Result<Akun> = authCall { api.profil() }

    suspend fun updateProfil(nama: String, fotoProfil: String?): Result<Akun> =
        authCall { api.updateProfil(ProfilRequest(nama, fotoProfil?.takeIf { it.isNotBlank() })) }

    suspend fun kategori(search: String? = null): Result<List<Kategori>> =
        authCall { api.kategori(search?.takeIf { it.isNotBlank() }) }

    suspend fun tambahKategori(nama: String, deskripsi: String?): Result<Kategori> =
        authCall { api.tambahKategori(KategoriRequest(nama, deskripsi?.takeIf { it.isNotBlank() })) }

    suspend fun ubahKategori(id: Long, nama: String, deskripsi: String?): Result<Kategori> =
        authCall { api.ubahKategori(id, KategoriRequest(nama, deskripsi?.takeIf { it.isNotBlank() })) }

    suspend fun hapusKategori(id: Long): Result<Unit> = authPesan { api.hapusKategori(id) }

    suspend fun produk(search: String? = null, status: String? = null): Result<List<Produk>> =
        authCall { api.produk(search?.takeIf { it.isNotBlank() }, status?.takeIf { it.isNotBlank() }) }

    suspend fun detailProduk(id: Long): Result<Produk> = authCall { api.detailProduk(id) }

    suspend fun tambahProduk(request: ProdukRequest): Result<Produk> = authCall { api.tambahProduk(request) }

    suspend fun ubahProduk(id: Long, request: ProdukRequest): Result<Produk> = authCall { api.ubahProduk(id, request) }

    suspend fun hapusProduk(id: Long): Result<Unit> = authPesan { api.hapusProduk(id) }

    suspend fun dokumen(produkId: Long, search: String? = null): Result<List<Dokumen>> =
        authCall { api.dokumen(produkId, search?.takeIf { it.isNotBlank() }) }

    suspend fun tambahDokumen(request: DokumenRequest): Result<Dokumen> = authCall { api.tambahDokumen(request) }

    suspend fun ubahDokumen(id: Long, request: DokumenUpdateRequest): Result<Dokumen> =
        authCall { api.ubahDokumen(id, request) }

    suspend fun hapusDokumen(id: Long): Result<Unit> = authPesan { api.hapusDokumen(id) }

    suspend fun riwayatServis(produkId: Long? = null, search: String? = null, status: String? = null): Result<List<RiwayatServis>> =
        authCall { api.riwayatServis(produkId, search?.takeIf { it.isNotBlank() }, status?.takeIf { it.isNotBlank() }) }

    suspend fun tambahRiwayat(request: RiwayatRequest): Result<RiwayatServis> = authCall { api.tambahRiwayat(request) }

    suspend fun ubahRiwayat(id: Long, request: RiwayatUpdateRequest): Result<RiwayatServis> =
        authCall { api.ubahRiwayat(id, request) }

    suspend fun hapusRiwayat(id: Long): Result<Unit> = authPesan { api.hapusRiwayat(id) }

    suspend fun akun(search: String? = null): Result<List<Akun>> =
        authCall { api.akun(search?.takeIf { it.isNotBlank() }) }

    suspend fun ubahPeran(id: Long, role: String): Result<Akun> = authCall { api.ubahPeran(id, PeranRequest(role)) }

    suspend fun hapusAkun(id: Long): Result<Unit> = authPesan { api.hapusAkun(id) }

    private suspend fun segarkanToken(): Boolean {
        val refresh = tokenStore.refreshToken()
        if (refresh.isNullOrEmpty()) {
            tokenStore.clear()
            return false
        }
        val hasil = api.refresh(RefreshRequest(refresh))
        val accessBaru = hasil.body()?.data?.accessToken
        if (hasil.isSuccessful && accessBaru != null) {
            tokenStore.saveAccessToken(accessBaru)
            return true
        }
        tokenStore.clear()
        return false
    }

    private suspend fun <T> authCall(block: suspend () -> Response<DataResponse<T>>): Result<T> {
        var response = block()
        if (response.code() == 401 && segarkanToken()) {
            response = block()
        }
        return toResult(response)
    }

    private suspend fun authPesan(block: suspend () -> Response<MessageResponse>): Result<Unit> {
        var response = block()
        if (response.code() == 401 && segarkanToken()) {
            response = block()
        }
        return toResultPesan(response)
    }

    private fun <T> toResult(response: Response<DataResponse<T>>): Result<T> {
        val data = if (response.isSuccessful) response.body()?.data else null
        if (data != null) return Result.success(data)

        if (response.isSuccessful) {
            return Result.failure(Exception("Data tidak ditemukan."))
        }
        val pesan = bacaPesan(response.errorBody()?.string()) ?: "Terjadi kesalahan (${response.code()})"
        return Result.failure(Exception(pesan))
    }

    private fun toResultPesan(response: Response<MessageResponse>): Result<Unit> {
        if (response.isSuccessful) return Result.success(Unit)
        val pesan = bacaPesan(response.errorBody()?.string()) ?: "Terjadi kesalahan (${response.code()})"
        return Result.failure(Exception(pesan))
    }

    private fun bacaPesan(raw: String?): String? {
        if (raw.isNullOrBlank()) return null

        return try {
            val obj = JsonParser.parseString(raw).asJsonObject
            val errors = obj.getAsJsonObject("errors")
            if (errors != null && errors.size() > 0) {
                val field = errors.entrySet().first().value.asJsonArray
                if (field.size() > 0) return field[0].asString
            }
            obj.get("message")?.takeIf { !it.isJsonNull }?.asString
        } catch (e: Exception) {
            null
        }
    }
}
