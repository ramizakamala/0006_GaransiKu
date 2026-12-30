package com.example.garansiku.ui.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garansiku.data.Akun
import com.example.garansiku.data.GaransiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfilState(
    val akun: Akun? = null,
    val nama: String = "",
    val foto: String = "",
    val loading: Boolean = true,
    val menyimpan: Boolean = false,
    val error: String? = null,
    val pesan: String? = null
)

class ProfilViewModel(private val repository: GaransiRepository) : ViewModel() {

    private val _state = MutableStateFlow(ProfilState())
    val state: StateFlow<ProfilState> = _state.asStateFlow()

    fun muat() {
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            repository.profil()
                .onSuccess { akun ->
                    _state.value = _state.value.copy(
                        akun = akun,
                        nama = akun.nama,
                        foto = akun.fotoProfil.orEmpty(),
                        loading = false
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(loading = false, error = e.message)
                }
        }
    }

    fun ubahNama(nama: String) {
        _state.value = _state.value.copy(nama = nama, error = null)
    }

    fun ubahFoto(foto: String) {
        _state.value = _state.value.copy(foto = foto)
    }

    fun simpan() {
        val s = _state.value
        if (s.nama.isBlank()) {
            _state.value = s.copy(error = "Nama wajib diisi.")
            return
        }
        _state.value = s.copy(menyimpan = true, error = null, pesan = null)
        viewModelScope.launch {
            repository.updateProfil(s.nama.trim(), s.foto)
                .onSuccess { akun ->
                    _state.value = _state.value.copy(
                        akun = akun,
                        nama = akun.nama,
                        foto = akun.fotoProfil.orEmpty(),
                        menyimpan = false,
                        pesan = "Profil berhasil diperbarui."
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(menyimpan = false, error = e.message)
                }
        }
    }

    fun bersihkanPesan() {
        _state.value = _state.value.copy(pesan = null)
    }

    fun keluar() {
        viewModelScope.launch { repository.logout() }
    }
}
