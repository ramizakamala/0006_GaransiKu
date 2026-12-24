package com.example.garansiku.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.garansiku.GaransiKuApp
import com.example.garansiku.ui.auth.AuthViewModel

fun CreationExtras.repository() = (this[APPLICATION_KEY] as GaransiKuApp).container.repository

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { AuthViewModel(repository()) }
    }
}
