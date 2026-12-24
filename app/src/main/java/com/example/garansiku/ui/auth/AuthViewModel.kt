package com.example.garansiku.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garansiku.data.GaransiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: GaransiRepository) : ViewModel() {

    private val _loginState = MutableStateFlow(LoginState())
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterState())
    val registerState: StateFlow<RegisterState> = _registerState.asStateFlow()

    fun ubahEmail(email: String) {
        _loginState.value = _loginState.value.copy(email = email, error = null)
    }

    fun ubahPassword(password: String) {
        _loginState.value = _loginState.value.copy(password = password, error = null)
    }

    fun masuk() {
        val state = _loginState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _loginState.value = state.copy(error = "Email dan kata sandi wajib diisi.")
            return
        }
        _loginState.value = state.copy(loading = true, error = null)
        viewModelScope.launch {
            val hasil = repository.login(state.email.trim(), state.password)
            hasil.onSuccess {
                _loginState.value = LoginState()
            }.onFailure { e ->
                _loginState.value = state.copy(loading = false, error = e.message)
            }
        }
    }

    fun resetLogin() {
        _loginState.value = LoginState()
    }

    fun ubahNama(nama: String) {
        _registerState.value = _registerState.value.copy(nama = nama, error = null)
    }

    fun ubahEmailDaftar(email: String) {
        _registerState.value = _registerState.value.copy(email = email, error = null)
    }

    fun ubahPasswordDaftar(password: String) {
        _registerState.value = _registerState.value.copy(password = password, error = null)
    }

    fun ubahKonfirmasi(konfirmasi: String) {
        _registerState.value = _registerState.value.copy(konfirmasi = konfirmasi, error = null)
    }

    fun daftar(onBerhasil: () -> Unit) {
        val state = _registerState.value
        if (state.nama.isBlank() || state.email.isBlank() || state.password.length < 8) {
            _registerState.value = state.copy(error = "Nama, email, dan kata sandi minimal 8 karakter wajib diisi.")
            return
        }
        if (state.password != state.konfirmasi) {
            _registerState.value = state.copy(error = "Konfirmasi kata sandi tidak sama.")
            return
        }
        _registerState.value = state.copy(loading = true, error = null)
        viewModelScope.launch {
            val hasil = repository.register(state.nama.trim(), state.email.trim(), state.password, state.konfirmasi)
            hasil.onSuccess {
                _registerState.value = RegisterState()
                onBerhasil()
            }.onFailure { e ->
                _registerState.value = state.copy(loading = false, error = e.message)
            }
        }
    }
}

data class LoginState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null
)

data class RegisterState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasi: String = "",
    val loading: Boolean = false,
    val error: String? = null
)
