package com.example.garansiku.ui.riwayat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garansiku.data.GaransiRepository
import com.example.garansiku.data.Produk
import com.example.garansiku.data.RiwayatServis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RiwayatState(
    val daftar: List<RiwayatServis> = emptyList(),
    val namaProduk: Map<Long, String> = emptyMap(),
    val query: String = "",
    val status: String = "",
    val loading: Boolean = true,
    val error: String? = null
)

class RiwayatViewModel(private val repository: GaransiRepository) : ViewModel() {

    private val _state = MutableStateFlow(RiwayatState())
    val state: StateFlow<RiwayatState> = _state.asStateFlow()

    fun muat() {
        val s = _state.value
        _state.value = s.copy(loading = true, error = null)
        viewModelScope.launch {
            val produk = repository.produk().getOrDefault(emptyList())
            val peta = produk.associate { it.id to it.namaProduk }
            repository.riwayatServis(search = s.query, status = s.status)
                .onSuccess { daftar ->
                    _state.value = _state.value.copy(daftar = daftar, namaProduk = peta, loading = false)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(loading = false, error = e.message)
                }
        }
    }

    fun ubahQuery(query: String) {
        _state.value = _state.value.copy(query = query)
    }

    fun ubahStatus(status: String) {
        _state.value = _state.value.copy(status = status)
        muat()
    }

    fun hapus(id: Long) {
        viewModelScope.launch {
            repository.hapusRiwayat(id).onSuccess { muat() }
        }
    }
}

data class FormRiwayatState(
    val editId: Long = 0,
    val produk: List<Produk> = emptyList(),
    val produkId: Long = 0,
    val tanggal: String = "",
    val tempat: String = "",
    val keluhan: String = "",
    val tindakan: String = "",
    val status: String = "proses",
    val foto: String = "",
    val loading: Boolean = true,
    val menyimpan: Boolean = false,
    val error: String? = null,
    val selesai: Boolean = false
)

class RiwayatFormViewModel(private val repository: GaransiRepository) : ViewModel() {

    private val _state = MutableStateFlow(FormRiwayatState())
    val state: StateFlow<FormRiwayatState> = _state.asStateFlow()

    fun muat(riwayatId: Long, produkId: Long) {
        _state.value = _state.value.copy(editId = riwayatId, produkId = produkId, loading = true)
        viewModelScope.launch {
            val produk = repository.produk().getOrDefault(emptyList())
            if (riwayatId == 0L) {
                _state.value = _state.value.copy(produk = produk, loading = false)
                return@launch
            }
            val riwayat = repository.riwayatServis(produkId = produkId)
                .getOrDefault(emptyList())
                .firstOrNull { it.id == riwayatId }
            if (riwayat == null) {
                _state.value = _state.value.copy(produk = produk, loading = false, error = "Data riwayat tidak ditemukan.")
                return@launch
            }
            _state.value = _state.value.copy(
                produk = produk,
                produkId = riwayat.produkId,
                tanggal = riwayat.tanggalServis.take(10),
                tempat = riwayat.tempatServis,
                keluhan = riwayat.keluhan,
                tindakan = riwayat.tindakan.orEmpty(),
                status = riwayat.status,
                foto = riwayat.fotoBukti.orEmpty(),
                loading = false
            )
        }
    }

    fun ubahProduk(id: Long) {
        _state.value = _state.value.copy(produkId = id, error = null)
    }

    fun ubahTanggal(nilai: String) {
        _state.value = _state.value.copy(tanggal = nilai, error = null)
    }

    fun ubahTempat(nilai: String) {
        _state.value = _state.value.copy(tempat = nilai)
    }

    fun ubahKeluhan(nilai: String) {
        _state.value = _state.value.copy(keluhan = nilai, error = null)
    }

    fun ubahTindakan(nilai: String) {
        _state.value = _state.value.copy(tindakan = nilai)
    }

    fun ubahStatus(nilai: String) {
        _state.value = _state.value.copy(status = nilai)
    }

    fun ubahFoto(nilai: String) {
        _state.value = _state.value.copy(foto = nilai)
    }

    fun simpan() {
        val s = _state.value
        if (s.editId == 0L && s.produkId == 0L) {
            _state.value = s.copy(error = "Produk wajib dipilih.")
            return
        }
        if (s.tanggal.length != 10) {
            _state.value = s.copy(error = "Tanggal servis harus berformat yyyy-MM-dd.")
            return
        }
        if (s.tempat.isBlank()) {
            _state.value = s.copy(error = "Tempat servis wajib diisi.")
            return
        }
        if (s.keluhan.isBlank()) {
            _state.value = s.copy(error = "Keluhan wajib diisi.")
            return
        }

        _state.value = s.copy(menyimpan = true, error = null)
        viewModelScope.launch {
            val hasil = if (s.editId == 0L) {
                repository.tambahRiwayat(
                    com.example.garansiku.data.RiwayatRequest(
                        produkId = s.produkId,
                        tanggalServis = s.tanggal.trim(),
                        tempatServis = s.tempat.trim(),
                        keluhan = s.keluhan.trim(),
                        tindakan = s.tindakan.trim().ifBlank { null },
                        status = s.status,
                        fotoBukti = s.foto.trim().ifBlank { null }
                    )
                )
            } else {
                repository.ubahRiwayat(
                    s.editId,
                    com.example.garansiku.data.RiwayatUpdateRequest(
                        tanggalServis = s.tanggal.trim(),
                        tempatServis = s.tempat.trim(),
                        keluhan = s.keluhan.trim(),
                        tindakan = s.tindakan.trim().ifBlank { null },
                        status = s.status,
                        fotoBukti = s.foto.trim().ifBlank { null }
                    )
                )
            }
            hasil.onSuccess {
                _state.value = _state.value.copy(menyimpan = false, selesai = true)
            }.onFailure { e ->
                _state.value = _state.value.copy(menyimpan = false, error = e.message)
            }
        }
    }
}
