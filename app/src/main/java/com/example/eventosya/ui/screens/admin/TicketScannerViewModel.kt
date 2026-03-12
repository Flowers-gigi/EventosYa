package com.example.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Ticket
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class ScannerUiState {
    object Idle : ScannerUiState()
    object Scanning : ScannerUiState()
    object Loading : ScannerUiState()
    data class Success(val ticket: Ticket) : ScannerUiState()
    data class Error(val message: String) : ScannerUiState()
}

class TicketScannerViewModel : ViewModel() {
    var uiState by mutableStateOf<ScannerUiState>(ScannerUiState.Idle)
        private set

    private val db = FirebaseFirestore.getInstance()

    fun onQrScanned(data: String) {
        if (uiState is ScannerUiState.Loading || uiState is ScannerUiState.Success) return

        // Formato esperado: TICKET-ticketId-eventId-userId
        val parts = data.split("-")
        if (parts.size < 2 || parts[0] != "TICKET") {
            uiState = ScannerUiState.Error("Código QR no válido para EventosYa")
            return
        }

        val ticketId = parts[1]
        validateTicket(ticketId)
    }

    private fun validateTicket(ticketId: String) {
        viewModelScope.launch {
            uiState = ScannerUiState.Loading
            try {
                val doc = db.collection("tickets").document(ticketId).get().await()
                val ticket = doc.toObject(Ticket::class.java)
                
                if (ticket != null) {
                    uiState = ScannerUiState.Success(ticket)
                } else {
                    uiState = ScannerUiState.Error("Ticket no encontrado en la base de datos")
                }
            } catch (e: Exception) {
                uiState = ScannerUiState.Error(e.localizedMessage ?: "Error al validar el ticket")
            }
        }
    }

    fun resetScanner() {
        uiState = ScannerUiState.Idle
    }
}
