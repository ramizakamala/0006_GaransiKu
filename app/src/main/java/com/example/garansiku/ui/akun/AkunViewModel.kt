package com.example.garansiku.ui.akun

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garansiku.data.Akun
import com.example.garansiku.data.GaransiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AkunState(
    val daftar: List<Akun> = emptyList(),
    val query: String = "",
    val loading: Boolean = true,
    val error: String? = null,
    val pesan: String? = null
)

class AkunViewModel(private val repository: GaransiRepository) : ViewModel() {

    private val _state = MutableStateFlow(AkunState())
    val state: StateFlow<AkunState> = _state.asStateFlow()

    fun muat() {
        val s = _state.value
        _state.value = s.copy(loading = true, error = null)
        viewModelScope.launch {
            repository.akun(s.query)
                .onSuccess { daftar ->
                    _state.value = _state.value.copy(daftar = daftar, loading = false)
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(loading = false, error = e.message)
                }
        }
    }

    fun ubahQuery(query: String) {
        _state.value = _state.value.copy(query = query)
    }

    fun ubahPeran(akun: Akun) {
        val peranBaru = if (akun.role == "admin") "pengguna" else "admin"
        viewModelScope.launch {
            repository.ubahPeran(akun.id, peranBaru)
                .onSuccess {
                    _state.value = _state.value.copy(pesan = "Peran ${akun.nama} diubah menjadi $peranBaru.")
                    muat()
                }
                .onFailure { e -> _state.value = _state.value.copy(pesan = e.message) }
        }
    }

    fun hapus(akun: Akun) {
        viewModelScope.launch {
            repository.hapusAkun(akun.id)
                .onSuccess {
                    _state.value = _state.value.copy(pesan = "Akun ${akun.nama} dihapus.")
                    muat()
                }
                .onFailure { e -> _state.value = _state.value.copy(pesan = e.message) }
        }
    }

    fun bersihkanPesan() {
        _state.value = _state.value.copy(pesan = null)
    }
}
