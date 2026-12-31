package com.example.garansiku.ui.produk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garansiku.data.DokumenRequest
import com.example.garansiku.data.DokumenUpdateRequest
import com.example.garansiku.data.Dokumen
import com.example.garansiku.data.GaransiRepository
import com.example.garansiku.data.Produk
import com.example.garansiku.data.RiwayatServis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailProdukState(
    val produkId: Long = 0,
    val produk: Produk? = null,
    val dokumen: List<Dokumen> = emptyList(),
    val riwayat: List<RiwayatServis> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val pesan: String? = null,
    val terhapus: Boolean = false,
    val kunciDokumen: String = ""
)

class ProdukDetailViewModel(private val repository: GaransiRepository) : ViewModel() {

    private val _state = MutableStateFlow(DetailProdukState())
    val state: StateFlow<DetailProdukState> = _state.asStateFlow()

    fun muat(produkId: Long) {
        _state.value = _state.value.copy(produkId = produkId, loading = true, error = null)
        viewModelScope.launch {
            repository.detailProduk(produkId)
                .onSuccess { produk ->
                    val dokumen = repository.dokumen(produkId, _state.value.kunciDokumen)
                        .getOrDefault(emptyList())
                    val riwayat = repository.riwayatServis(produkId = produkId).getOrDefault(emptyList())
                    _state.value = _state.value.copy(
                        produk = produk,
                        dokumen = dokumen,
                        riwayat = riwayat,
                        loading = false
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(loading = false, error = e.message)
                }
        }
    }

    fun bersihkanPesan() {
        _state.value = _state.value.copy(pesan = null)
    }

    fun hapusProduk() {
        val id = _state.value.produkId
        viewModelScope.launch {
            repository.hapusProduk(id)
                .onSuccess { _state.value = _state.value.copy(terhapus = true) }
                .onFailure { e -> _state.value = _state.value.copy(pesan = e.message) }
        }
    }

    fun simpanDokumen(
        dokumenId: Long,
        jenis: String,
        namaBerkas: String,
        pathBerkas: String,
        keterangan: String
    ) {
        if (namaBerkas.isBlank() || pathBerkas.isBlank()) {
            _state.value = _state.value.copy(pesan = "Nama berkas dan lokasi berkas wajib diisi.")
            return
        }
        val produkId = _state.value.produkId
        viewModelScope.launch {
            val hasil = if (dokumenId == 0L) {
                repository.tambahDokumen(
                    DokumenRequest(
                        produkId = produkId,
                        jenisDokumen = jenis,
                        namaBerkas = namaBerkas.trim(),
                        pathBerkas = pathBerkas.trim(),
                        keterangan = keterangan.trim().ifBlank { null }
                    )
                )
            } else {
                repository.ubahDokumen(
                    dokumenId,
                    DokumenUpdateRequest(
                        jenisDokumen = jenis,
                        namaBerkas = namaBerkas.trim(),
                        pathBerkas = pathBerkas.trim(),
                        keterangan = keterangan.trim().ifBlank { null }
                    )
                )
            }
            hasil.onSuccess {
                _state.value = _state.value.copy(pesan = "Dokumen tersimpan.")
                muat(produkId)
            }.onFailure { e ->
                _state.value = _state.value.copy(pesan = e.message)
            }
        }
    }

    fun cariDokumen(kunci: String) {
        val produkId = _state.value.produkId
        _state.value = _state.value.copy(kunciDokumen = kunci)
        viewModelScope.launch {
            repository.dokumen(produkId, kunci)
                .onSuccess { _state.value = _state.value.copy(dokumen = it) }
                .onFailure { e -> _state.value = _state.value.copy(pesan = e.message) }
        }
    }

    fun hapusDokumen(dokumenId: Long) {
        val produkId = _state.value.produkId
        viewModelScope.launch {
            repository.hapusDokumen(dokumenId)
                .onSuccess { muat(produkId) }
                .onFailure { e -> _state.value = _state.value.copy(pesan = e.message) }
        }
    }

    fun hapusRiwayat(riwayatId: Long) {
        val produkId = _state.value.produkId
        viewModelScope.launch {
            repository.hapusRiwayat(riwayatId)
                .onSuccess { muat(produkId) }
                .onFailure { e -> _state.value = _state.value.copy(pesan = e.message) }
        }
    }
}
