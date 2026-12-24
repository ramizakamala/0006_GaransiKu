package com.example.garansiku.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("register")
    suspend fun register(@Body body: RegisterRequest): Response<DataResponse<Akun>>

    @POST("login")
    suspend fun login(@Body body: LoginRequest): Response<DataResponse<AuthPayload>>

    @POST("refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<DataResponse<RefreshPayload>>

    @POST("logout")
    suspend fun logout(): Response<MessageResponse>

    @GET("profil")
    suspend fun profil(): Response<DataResponse<Akun>>

    @PUT("profil")
    suspend fun updateProfil(@Body body: ProfilRequest): Response<DataResponse<Akun>>

    @GET("kategori")
    suspend fun kategori(@Query("search") search: String? = null): Response<DataResponse<List<Kategori>>>

    @POST("kategori")
    suspend fun tambahKategori(@Body body: KategoriRequest): Response<DataResponse<Kategori>>

    @PUT("kategori/{id}")
    suspend fun ubahKategori(@Path("id") id: Long, @Body body: KategoriRequest): Response<DataResponse<Kategori>>

    @DELETE("kategori/{id}")
    suspend fun hapusKategori(@Path("id") id: Long): Response<MessageResponse>

    @GET("produk")
    suspend fun produk(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<DataResponse<List<Produk>>>

    @POST("produk")
    suspend fun tambahProduk(@Body body: ProdukRequest): Response<DataResponse<Produk>>

    @GET("produk/{id}")
    suspend fun detailProduk(@Path("id") id: Long): Response<DataResponse<Produk>>

    @PUT("produk/{id}")
    suspend fun ubahProduk(@Path("id") id: Long, @Body body: ProdukRequest): Response<DataResponse<Produk>>

    @DELETE("produk/{id}")
    suspend fun hapusProduk(@Path("id") id: Long): Response<MessageResponse>

    @GET("produk/{id}/dokumen")
    suspend fun dokumen(
        @Path("id") produkId: Long,
        @Query("search") search: String? = null
    ): Response<DataResponse<List<Dokumen>>>

    @POST("dokumen")
    suspend fun tambahDokumen(@Body body: DokumenRequest): Response<DataResponse<Dokumen>>

    @PUT("dokumen/{id}")
    suspend fun ubahDokumen(@Path("id") id: Long, @Body body: DokumenUpdateRequest): Response<DataResponse<Dokumen>>

    @DELETE("dokumen/{id}")
    suspend fun hapusDokumen(@Path("id") id: Long): Response<MessageResponse>

    @GET("riwayat-servis")
    suspend fun riwayatServis(
        @Query("produk_id") produkId: Long? = null,
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<DataResponse<List<RiwayatServis>>>

    @POST("riwayat-servis")
    suspend fun tambahRiwayat(@Body body: RiwayatRequest): Response<DataResponse<RiwayatServis>>

    @PUT("riwayat-servis/{id}")
    suspend fun ubahRiwayat(@Path("id") id: Long, @Body body: RiwayatUpdateRequest): Response<DataResponse<RiwayatServis>>

    @DELETE("riwayat-servis/{id}")
    suspend fun hapusRiwayat(@Path("id") id: Long): Response<MessageResponse>

    @GET("akun")
    suspend fun akun(@Query("search") search: String? = null): Response<DataResponse<List<Akun>>>

    @PUT("akun/{id}/peran")
    suspend fun ubahPeran(@Path("id") id: Long, @Body body: PeranRequest): Response<DataResponse<Akun>>

    @DELETE("akun/{id}")
    suspend fun hapusAkun(@Path("id") id: Long): Response<MessageResponse>
}
