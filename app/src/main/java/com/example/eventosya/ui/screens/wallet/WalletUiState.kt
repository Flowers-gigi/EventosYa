package com.example.eventosya.ui.screens.wallet

sealed class WalletUiState {
    object Idle : WalletUiState()
    data class Ready(val isWalletAvailable: Boolean) : WalletUiState()
    object PassSaved : WalletUiState()
    data class Error(val message: String) : WalletUiState()
}
