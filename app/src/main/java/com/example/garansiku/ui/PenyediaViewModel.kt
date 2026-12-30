package com.example.garansiku.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.garansiku.GaransiKuApp
import com.example.garansiku.ui.akun.AkunViewModel
import com.example.garansiku.ui.auth.AuthViewModel
import com.example.garansiku.ui.beranda.BerandaViewModel
import com.example.garansiku.ui.kategori.KategoriViewModel
import com.example.garansiku.ui.produk.ProdukDetailViewModel
import com.example.garansiku.ui.produk.ProdukFormViewModel
import com.example.garansiku.ui.produk.ProdukViewModel
import com.example.garansiku.ui.profil.ProfilViewModel
import com.example.garansiku.ui.riwayat.RiwayatFormViewModel
import com.example.garansiku.ui.riwayat.RiwayatViewModel

fun CreationExtras.repository() = (this[APPLICATION_KEY] as GaransiKuApp).container.repository

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { AuthViewModel(repository()) }
        initializer { BerandaViewModel(repository()) }
        initializer { ProdukViewModel(repository()) }
        initializer { ProdukFormViewModel(repository()) }
        initializer { ProdukDetailViewModel(repository()) }
        initializer { RiwayatViewModel(repository()) }
        initializer { RiwayatFormViewModel(repository()) }
        initializer { KategoriViewModel(repository()) }
        initializer { AkunViewModel(repository()) }
        initializer { ProfilViewModel(repository()) }
    }
}
