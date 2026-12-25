package com.example.gamevault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.gamevault.ui.navigation.AppNavigation
import com.example.gamevault.ui.theme.GameVaultTheme
import com.example.gamevault.data.remote.ApiClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiClient.init(applicationContext) // <-- Tambahkan baris ini sebelum setContent
        setContent {
            GameVaultTheme {
                AppNavigation()
            }
        }
    }
}