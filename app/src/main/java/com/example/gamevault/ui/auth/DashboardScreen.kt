package com.example.gamevault.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AuthViewModel,
    onLoggedOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val user = uiState.currentUser
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Keluar") },
            text = { Text("Apakah Anda yakin ingin keluar dari sesi GameVault?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout(onLoggedOut)
                    }
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GameVault Dashboard") },
                actions = {
                    TextButton(onClick = { showLogoutDialog = true }) {
                        Text("Logout")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Halo, ${user?.fullName ?: "Pengguna"}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Peran Aktif: ${user?.role ?: "-"} (${user?.email ?: "-"})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Role-Based UI (REQ-9)
            if (user?.role == "ADMIN") {
                Text("Menu Administrator", style = MaterialTheme.typography.titleMedium)
                RoleMenuCard("Manajemen Pengguna (CRUDS 1)", "Akan diaktifkan pada Minggu 12")
                RoleMenuCard("Manajemen Master Genre (CRUDS 2)", "Akan diaktifkan pada Minggu 12")
                RoleMenuCard("Manajemen Katalog Game (CRUDS 3)", "Akan diaktifkan pada Minggu 13")
                RoleMenuCard("Pantau & Moderasi Jurnal", "Akan diaktifkan pada Minggu 14")
            } else {
                Text("Menu Gamer", style = MaterialTheme.typography.titleMedium)
                RoleMenuCard("Jelajah Katalog Game & Genre", "Akan diaktifkan pada Minggu 12–13")
                RoleMenuCard("Jurnal & Review Bermain Saya (CRUDS 4)", "Akan diaktifkan pada Minggu 14")
                RoleMenuCard("Arsip File Rekap Lokal .txt (CRUDS 5)", "Akan diaktifkan pada Minggu 15")
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Keluar (Logout)")
            }
        }
    }
}

@Composable
private fun RoleMenuCard(title: String, subtitle: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}