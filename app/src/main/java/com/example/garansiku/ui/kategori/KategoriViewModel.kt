package com.example.garansiku.ui.kategori

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garansiku.data.GaransiRepository
import com.example.garansiku.data.Kategori
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class KategoriState(
    val daftar: List<Kategori> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val dialogTerbuka: Boolean = false,
    val editId: Long = 0,
    val nama: String = "",
    val deskripsi: String = "",
    val menyimpan: Boolean = false,
    val pesanDialog: String? = null
)

class KategoriViewModel(private val repository: GaransiRepository) : ViewModel() {

    private val _state = MutableStateFlow(KategoriState())
    val state: StateFlow<KategoriState> = _state.asStateFlow()

    fun muat() {
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            repository.kategori()
                .onSuccess { daftar ->
                    _state.value = _state.value.copy(daftar = daftar, loading = false)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(loading = false, error = e.message)
                }
        }
    }

    fun bukaTambah() {
        _state.value = _state.value.copy(
            dialogTerbuka = true,
            editId = 0,
            nama = "",
            deskripsi = "",
            pesanDialog = null
        )
    }

    fun bukaUbah(kategori: Kategori) {
        _state.value = _state.value.copy(
            dialogTerbuka = true,
            editId = kategori.id,
            nama = kategori.namaKategori,
            deskripsi = kategori.deskripsi.orEmpty(),
            pesanDialog = null
        )
    }

    fun tutupDialog() {
        _state.value = _state.value.copy(dialogTerbuka = false, pesanDialog = null)
    }

    fun ubahNama(nama: String) {
        _state.value = _state.value.copy(nama = nama, pesanDialog = null)
    }

    fun ubahDeskripsi(deskripsi: String) {
        _state.value = _state.value.copy(deskripsi = deskripsi)
    }

    fun simpan() {
        val s = _state.value
        if (s.nama.isBlank()) {
            _state.value = s.copy(pesanDialog = "Nama kategori wajib diisi.")
            return
        }
        _state.value = s.copy(menyimpan = true, pesanDialog = null)
        viewModelScope.launch {
            val hasil = if (s.editId == 0L) {
                repository.tambahKategori(s.nama.trim(), s.deskripsi)
            } else {
                repository.ubahKategori(s.editId, s.nama.trim(), s.deskripsi)
            }
            hasil.onSuccess {
                _state.value = _state.value.copy(dialogTerbuka = false, menyimpan = false)
                muat()
            }.onFailure { e ->
                _state.value = _state.value.copy(menyimpan = false, pesanDialog = e.message)
            }
        }
    }

    fun hapus(id: Long) {
        viewModelScope.launch {
            repository.hapusKategori(id)
                .onSuccess { muat() }
                .onFailure { e -> _state.value = _state.value.copy(error = e.message) }
        }
    }
}
