package com.example.garansiku.ui.produk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garansiku.data.GaransiRepository
import com.example.garansiku.data.Produk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProdukState(
    val daftar: List<Produk> = emptyList(),
    val query: String = "",
    val status: String = "",
    val loading: Boolean = true,
    val error: String? = null
)

class ProdukViewModel(private val repository: GaransiRepository) : ViewModel() {

    private val _state = MutableStateFlow(ProdukState())
    val state: StateFlow<ProdukState> = _state.asStateFlow()

    fun muat() {
        val sekarang = _state.value
        _state.value = sekarang.copy(loading = true, error = null)
        viewModelScope.launch {
            repository.produk(sekarang.query, sekarang.status)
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

    fun ubahStatus(status: String) {
        _state.value = _state.value.copy(status = status)
        muat()
    }

    fun hapus(id: Long) {
        viewModelScope.launch {
            repository.hapusProduk(id).onSuccess { muat() }
        }
    }
}
