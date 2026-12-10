package com.example.gamevault.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.gamevault.R
import com.example.gamevault.ui.components.ErrorStateView

@Composable
fun SplashScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.checkSession()
    }

    LaunchedEffect(uiState.isSessionChecked, uiState.isStartupNetworkError) {
        if (uiState.isSessionChecked && !uiState.isStartupNetworkError) {
            if (uiState.currentUser != null) {
                onNavigateToDashboard()
            } else {
                onNavigateToLogin()
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        if (uiState.isStartupNetworkError && uiState.errorMessage != null) {
            ErrorStateView(
                message = uiState.errorMessage!!,
                onRetry = { viewModel.checkSession() },
                secondaryActionLabel = stringResource(R.string.btn_go_to_login),
                onSecondaryAction = {
                    viewModel.clearMessages()
                    onNavigateToLogin()
                }
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
                Text(
                    text = stringResource(R.string.splash_checking_session),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxl)))
                CircularProgressIndicator()
            }
        }
    }
}