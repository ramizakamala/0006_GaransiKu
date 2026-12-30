package com.example.garansiku.ui.beranda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garansiku.data.GaransiRepository
import com.example.garansiku.data.Produk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BerandaState(
    val role: String = "pengguna",
    val loading: Boolean = true,
    val error: String? = null,
    val nama: String = "",
    val totalProduk: Int = 0,
    val produkAktif: Int = 0,
    val produkSegera: Int = 0,
    val produkBerakhir: Int = 0,
    val daftarSegera: List<Produk> = emptyList(),
    val jumlahKategori: Int = 0,
    val jumlahAkun: Int = 0
)

class BerandaViewModel(private val repository: GaransiRepository) : ViewModel() {

    private val _state = MutableStateFlow(BerandaState())
    val state: StateFlow<BerandaState> = _state.asStateFlow()

    fun muat(role: String) {
        _state.value = _state.value.copy(role = role, loading = true, error = null)
        viewModelScope.launch {
            repository.profil().onSuccess { akun ->
                _state.value = _state.value.copy(nama = akun.nama, role = akun.role)
            }

            if (role == "admin") {
                val kategori = repository.kategori()
                val akun = repository.akun()
                val gagal = kategori.exceptionOrNull() ?: akun.exceptionOrNull()
                if (gagal != null) {
                    _state.value = _state.value.copy(loading = false, error = gagal.message)
                    return@launch
                }
                _state.value = _state.value.copy(
                    loading = false,
                    jumlahKategori = kategori.getOrNull()?.size ?: 0,
                    jumlahAkun = akun.getOrNull()?.size ?: 0
                )
            } else {
                repository.produk().onSuccess { daftar ->
                    _state.value = _state.value.copy(
                        loading = false,
                        totalProduk = daftar.size,
                        produkAktif = daftar.count { it.statusGaransi == "aktif" },
                        produkSegera = daftar.count { it.statusGaransi == "segera_berakhir" },
                        produkBerakhir = daftar.count { it.statusGaransi == "berakhir" },
                        daftarSegera = daftar.filter { it.statusGaransi == "segera_berakhir" }
                    )
                }.onFailure { e ->
                    _state.value = _state.value.copy(loading = false, error = e.message)
                }
            }
        }
    }
}
