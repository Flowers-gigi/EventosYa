package com.example.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Ticket
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch

sealed class AdminTicketsUiState {
    object Loading : AdminTicketsUiState()
    data class Success(val tickets: List<Ticket>) : AdminTicketsUiState()
    data class Error(val message: String) : AdminTicketsUiState()
}

class AdminTicketsViewModel : ViewModel() {
    var uiState by mutableStateOf<AdminTicketsUiState>(AdminTicketsUiState.Loading)
        private set

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var ticketsListener: ListenerRegistration? = null

    init {
        observeTickets()
    }

    private fun observeTickets() {
        val userId = auth.currentUser?.uid ?: return
        uiState = AdminTicketsUiState.Loading
        
        // Eliminamos el .orderBy de la consulta de Firestore para evitar el error de índice
        // Ahora el filtrado se hace en el servidor y el ordenamiento en la app (cliente)
        ticketsListener = db.collection("tickets")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    uiState = AdminTicketsUiState.Error(error.localizedMessage ?: "Error al cargar tickets")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val tickets = snapshot.toObjects(Ticket::class.java)
                        .sortedByDescending { it.purchaseDate } // Ordenamos aquí en memoria
                    uiState = AdminTicketsUiState.Success(tickets)
                }
            }
    }

    override fun onCleared() {
        super.onCleared()
        ticketsListener?.remove()
    }
}
