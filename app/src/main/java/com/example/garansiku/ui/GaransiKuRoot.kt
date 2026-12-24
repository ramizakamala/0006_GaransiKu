package com.example.garansiku.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.garansiku.data.GaransiRepository
import com.example.garansiku.ui.auth.AuthViewModel
import com.example.garansiku.ui.auth.LoginScreen
import com.example.garansiku.ui.auth.RegisterScreen
import com.example.garansiku.ui.components.LoadingBox
import kotlinx.coroutines.launch

@Composable
fun GaransiKuRoot(repository: GaransiRepository) {
    val loggedIn by repository.loggedIn.collectAsState(initial = null)
    val role by repository.role.collectAsState(initial = "")

    when (loggedIn) {
        null -> LoadingBox()
        false -> AuthFlow()
        true -> BerandaSementara(role = role, repository = repository)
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
private fun BerandaSementara(role: String, repository: GaransiRepository) {
    val scope = rememberCoroutineScope()
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("GaransiKu", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text("Masuk sebagai: $role")
            Spacer(Modifier.height(24.dp))
            Button(onClick = { scope.launch { repository.logout() } }) {
                Text("Keluar")
            }
        }
    }
}
