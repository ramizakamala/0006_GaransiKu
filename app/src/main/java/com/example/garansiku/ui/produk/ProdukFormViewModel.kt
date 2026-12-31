package com.example.garansiku.ui.produk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garansiku.data.GaransiRepository
import com.example.garansiku.data.Kategori
import com.example.garansiku.data.ProdukRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

data class FormProdukState(
    val editId: Long = 0,
    val kategori: List<Kategori> = emptyList(),
    val kategoriId: Long = 0,
    val nama: String = "",
    val merek: String = "",
    val nomorSeri: String = "",
    val tanggal: String = "",
    val durasi: String = "",
    val catatan: String = "",
    val foto: String = "",
    val loading: Boolean = true,
    val menyimpan: Boolean = false,
    val error: String? = null,
    val selesai: Boolean = false
)

class ProdukFormViewModel(private val repository: GaransiRepository) : ViewModel() {

    private val _state = MutableStateFlow(FormProdukState())
    val state: StateFlow<FormProdukState> = _state.asStateFlow()

    fun muat(produkId: Long) {
        _state.value = _state.value.copy(editId = produkId, loading = true, error = null)
        viewModelScope.launch {
            val kategori = repository.kategori()
            if (kategori.isFailure) {
                _state.value = _state.value.copy(loading = false, error = kategori.exceptionOrNull()?.message)
                return@launch
            }
            val daftarKategori = kategori.getOrDefault(emptyList())
            if (produkId == 0L) {
                _state.value = _state.value.copy(kategori = daftarKategori, loading = false)
                return@launch
            }
            repository.detailProduk(produkId)
                .onSuccess { produk ->
                    _state.value = _state.value.copy(
                        kategori = daftarKategori,
                        kategoriId = produk.kategoriId,
                        nama = produk.namaProduk,
                        merek = produk.merek.orEmpty(),
                        nomorSeri = produk.nomorSeri.orEmpty(),
                        tanggal = produk.tanggalPembelian.take(10),
                        durasi = produk.durasiGaransiBulan.toString(),
                        catatan = produk.catatan.orEmpty(),
                        foto = produk.fotoProduk.orEmpty(),
                        loading = false
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(loading = false, error = e.message)
                }
        }
    }

    fun ubahKategori(id: Long) {
        _state.value = _state.value.copy(kategoriId = id, error = null)
    }

    fun ubahNama(nama: String) {
        _state.value = _state.value.copy(nama = nama, error = null)
    }

    fun ubahMerek(merek: String) {
        _state.value = _state.value.copy(merek = merek)
    }

    fun ubahNomorSeri(nomor: String) {
        _state.value = _state.value.copy(nomorSeri = nomor)
    }

    fun ubahTanggal(tanggal: String) {
        _state.value = _state.value.copy(tanggal = tanggal, error = null)
    }

    fun ubahDurasi(durasi: String) {
        _state.value = _state.value.copy(durasi = durasi.filter { it.isDigit() }, error = null)
    }

    fun ubahCatatan(catatan: String) {
        _state.value = _state.value.copy(catatan = catatan)
    }

    fun ubahFoto(foto: String) {
        _state.value = _state.value.copy(foto = foto)
    }

    fun simpan() {
        val s = _state.value
        if (s.kategoriId == 0L) {
            _state.value = s.copy(error = "Kategori produk wajib dipilih.")
            return
        }
        if (s.nama.isBlank()) {
            _state.value = s.copy(error = "Nama produk wajib diisi.")
            return
        }
        if (!tanggalValid(s.tanggal)) {
            _state.value = s.copy(error = "Tanggal pembelian harus berformat yyyy-MM-dd.")
            return
        }
        val durasi = s.durasi.toIntOrNull()
        if (durasi == null || durasi < 1) {
            _state.value = s.copy(error = "Durasi garansi minimal 1 bulan.")
            return
        }

        val permintaan = ProdukRequest(
            kategoriId = s.kategoriId,
            namaProduk = s.nama.trim(),
            merek = s.merek.trim().ifBlank { null },
            nomorSeri = s.nomorSeri.trim().ifBlank { null },
            tanggalPembelian = s.tanggal.trim(),
            durasiGaransiBulan = durasi,
            catatan = s.catatan.trim().ifBlank { null },
            fotoProduk = s.foto.trim().ifBlank { null }
        )

        _state.value = s.copy(menyimpan = true, error = null)
        viewModelScope.launch {
            val hasil = if (s.editId == 0L) {
                repository.tambahProduk(permintaan)
            } else {
                repository.ubahProduk(s.editId, permintaan)
            }
            hasil.onSuccess {
                _state.value = _state.value.copy(menyimpan = false, selesai = true)
            }.onFailure { e ->
                _state.value = _state.value.copy(menyimpan = false, error = e.message)
            }
        }
    }

    private fun tanggalValid(nilai: String): Boolean {
        val teks = nilai.trim()
        if (teks.length != 10) return false
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            format.isLenient = false
            format.parse(teks) != null
        } catch (e: Exception) {
            false
        }
    }
}
