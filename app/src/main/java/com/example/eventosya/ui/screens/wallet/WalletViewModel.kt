package com.example.eventosya.ui.screens.wallet

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Ticket
import com.google.android.gms.pay.Pay
import com.google.android.gms.pay.PayApiAvailabilityStatus
import com.google.android.gms.pay.PayClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

class WalletViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<WalletUiState>(WalletUiState.Idle)
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    private var walletClient: PayClient? = null

    fun initWalletClient(activity: Activity) {
        if (walletClient == null) {
            walletClient = Pay.getClient(activity)
        }
    }

    fun checkWalletAvailability() {
        viewModelScope.launch {
            try {
                val status = walletClient?.getPayApiAvailabilityStatus(PayClient.RequestType.SAVE_PASSES)?.await()
                val isAvailable = status == PayApiAvailabilityStatus.AVAILABLE
                _uiState.value = WalletUiState.Ready(isAvailable)
            } catch (e: Exception) {
                Log.e("Wallet", "Error checking availability: ${e.message}")
                _uiState.value = WalletUiState.Error("Google Wallet no disponible")
            }
        }
    }

    fun savePass(activity: Activity, ticket: Ticket) {
        val signedJwt = generateFakeJwt(ticket)
        viewModelScope.launch {
            try {
                walletClient?.savePasses(signedJwt, activity, 0)
                _uiState.value = WalletUiState.PassSaved
            } catch (e: Exception) {
                _uiState.value = WalletUiState.Error("No se pudo abrir Google Wallet")
            }
        }
    }

    private fun generateFakeJwt(ticket: Ticket): String {
        // Tu Issuer ID oficial
        val issuerId = "3388000000023095762"
        
        val passJson = JSONObject().apply {
            put("iss", issuerId)
            put("aud", "google")
            put("typ", "savetowallet")
            put("payload", JSONObject().apply {
                put("eventTicketObjects", listOf(JSONObject().apply {
                    put("id", "$issuerId.${ticket.id}")
                    // Actualizado para coincidir con el ID de la consola: eventosya_final
                    put("classId", "$issuerId.eventosya_final")
                    put("state", "ACTIVE")
                    put("barcode", JSONObject().apply {
                        put("type", "QR_CODE")
                        put("value", ticket.qrCodeData)
                    })
                }))
            })
        }.toString()

        return "header.$passJson.signature"
    }
}
