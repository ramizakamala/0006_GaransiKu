package com.example.garansiku.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.garansiku.data.GaransiRepository
import com.example.garansiku.ui.akun.AkunScreen
import com.example.garansiku.ui.auth.AuthViewModel
import com.example.garansiku.ui.auth.LoginScreen
import com.example.garansiku.ui.auth.RegisterScreen
import com.example.garansiku.ui.beranda.BerandaScreen
import com.example.garansiku.ui.components.LoadingBox
import com.example.garansiku.ui.kategori.KategoriScreen
import com.example.garansiku.ui.nav.Rute
import com.example.garansiku.ui.produk.DokumenPenampilScreen
import com.example.garansiku.ui.produk.ProdukDetailScreen
import com.example.garansiku.ui.produk.ProdukFormScreen
import com.example.garansiku.ui.produk.ProdukScreen
import com.example.garansiku.ui.profil.ProfilScreen
import com.example.garansiku.ui.riwayat.RiwayatFormScreen
import com.example.garansiku.ui.riwayat.RiwayatScreen

private data class TabUtama(val rute: String, val label: String, val ikon: ImageVector)

@Composable
fun GaransiKuRoot(repository: GaransiRepository) {
    val loggedIn by repository.loggedIn.collectAsState(initial = null)
    val role by repository.role.collectAsState(initial = "")

    when (loggedIn) {
        null -> LoadingBox()
        false -> AuthFlow()
        true -> AreaUtama(role = role)
    }
}

@Composable
private fun AuthFlow(authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)) {
    var tampilDaftar by remember { mutableStateOf(false) }
    val loginState by authViewModel.loginState.collectAsState()
    val registerState by authViewModel.registerState.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        if (tampilDaftar) {
            RegisterScreen(
                state = registerState,
                onNamaChange = authViewModel::ubahNama,
                onEmailChange = authViewModel::ubahEmailDaftar,
                onPasswordChange = authViewModel::ubahPasswordDaftar,
                onKonfirmasiChange = authViewModel::ubahKonfirmasi,
                onDaftar = {
                    authViewModel.daftar {
                        tampilDaftar = false
                        authViewModel.resetLogin()
                    }
                },
                onKeMasuk = { tampilDaftar = false }
            )
        } else {
            LoginScreen(
                state = loginState,
                onEmailChange = authViewModel::ubahEmail,
                onPasswordChange = authViewModel::ubahPassword,
                onMasuk = { authViewModel.masuk() },
                onKeDaftar = { tampilDaftar = true }
            )
        }
    }
}

@Composable
private fun AreaUtama(role: String) {
    val nav = rememberNavController()
    val entri by nav.currentBackStackEntryAsState()
    val ruteAktif = entri?.destination?.route
    val tab = if (role == "admin") {
        listOf(
            TabUtama(Rute.BERANDA, "Beranda", Icons.Filled.Home),
            TabUtama(Rute.KATEGORI, "Kategori", Icons.Filled.Category),
            TabUtama(Rute.AKUN, "Akun", Icons.Filled.ManageAccounts),
            TabUtama(Rute.PROFIL, "Profil", Icons.Filled.Person)
        )
    } else {
        listOf(
            TabUtama(Rute.BERANDA, "Beranda", Icons.Filled.Home),
            TabUtama(Rute.PRODUK, "Produk", Icons.Filled.Inventory2),
            TabUtama(Rute.RIWAYAT, "Servis", Icons.Filled.Handyman),
            TabUtama(Rute.PROFIL, "Profil", Icons.Filled.Person)
        )
    }

    Scaffold(
        bottomBar = {
            if (tab.any { it.rute == ruteAktif }) {
                NavigationBar {
                    tab.forEach { item ->
                        NavigationBarItem(
                            selected = ruteAktif == item.rute,
                            onClick = { pindahTab(nav, item.rute) },
                            icon = { Icon(item.ikon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Rute.BERANDA,
            modifier = Modifier.padding(padding)
        ) {
            composable(Rute.BERANDA) {
                if (role == "admin") {
                    BerandaScreen(
                        role = role,
                        onBukaProduk = {},
                        onDetailProduk = {},
                        onBukaRiwayat = {},
                        onBukaKategori = { pindahTab(nav, Rute.KATEGORI) },
                        onBukaAkun = { pindahTab(nav, Rute.AKUN) }
                    )
                } else {
                    BerandaScreen(
                        role = role,
                        onBukaProduk = { pindahTab(nav, Rute.PRODUK) },
                        onDetailProduk = { nav.navigate(Rute.detail(it)) },
                        onBukaRiwayat = { pindahTab(nav, Rute.RIWAYAT) },
                        onBukaKategori = {},
                        onBukaAkun = {}
                    )
                }
            }
            composable(Rute.PRODUK) {
                ProdukScreen(
                    onTambah = { nav.navigate(Rute.formProduk()) },
                    onDetail = { nav.navigate(Rute.detail(it)) }
                )
            }
            composable(
                route = Rute.PRODUK_DETAIL,
                arguments = listOf(navArgument("produkId") { type = NavType.LongType })
            ) { entriDetail ->
                ProdukDetailScreen(
                    produkId = entriDetail.arguments?.getLong("produkId") ?: 0L,
                    onKembali = { nav.popBackStack() },
                    onUbahProduk = { nav.navigate(Rute.formProduk(it)) },
                    onTambahRiwayat = { nav.navigate(Rute.formRiwayat(produkId = it)) },
                    onUbahRiwayat = { riwayatId, produkId ->
                        nav.navigate(Rute.formRiwayat(riwayatId = riwayatId, produkId = produkId))
                    },
                    onBukaDokumen = { nama, path -> nav.navigate(Rute.dokumen(nama, path)) }
                )
            }
            composable(
                route = Rute.DOKUMEN,
                arguments = listOf(
                    navArgument("nama") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                    navArgument("path") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { entriDokumen ->
                DokumenPenampilScreen(
                    namaBerkas = entriDokumen.arguments?.getString("nama").orEmpty(),
                    pathBerkas = entriDokumen.arguments?.getString("path").orEmpty(),
                    onKembali = { nav.popBackStack() }
                )
            }
            composable(
                route = Rute.PRODUK_FORM,
                arguments = listOf(navArgument("produkId") {
                    type = NavType.LongType
                    defaultValue = 0L
                })
            ) { entriForm ->
                ProdukFormScreen(
                    produkId = entriForm.arguments?.getLong("produkId") ?: 0L,
                    onSelesai = { nav.popBackStack() }
                )
            }
            composable(Rute.RIWAYAT) {
                RiwayatScreen(
                    onTambah = { nav.navigate(Rute.formRiwayat()) },
                    onUbah = { riwayatId, produkId ->
                        nav.navigate(Rute.formRiwayat(riwayatId = riwayatId, produkId = produkId))
                    }
                )
            }
            composable(
                route = Rute.RIWAYAT_FORM,
                arguments = listOf(
                    navArgument("riwayatId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                    navArgument("produkId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    }
                )
            ) { entriRiwayat ->
                RiwayatFormScreen(
                    riwayatId = entriRiwayat.arguments?.getLong("riwayatId") ?: 0L,
                    produkId = entriRiwayat.arguments?.getLong("produkId") ?: 0L,
                    onSelesai = { nav.popBackStack() }
                )
            }
            composable(Rute.KATEGORI) { KategoriScreen() }
            composable(Rute.AKUN) { AkunScreen() }
            composable(Rute.PROFIL) { ProfilScreen() }
        }
    }
}

private fun pindahTab(nav: NavHostController, rute: String) {
    nav.navigate(rute) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
