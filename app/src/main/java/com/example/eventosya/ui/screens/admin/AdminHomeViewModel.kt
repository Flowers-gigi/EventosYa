package com.example.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Event
import com.example.eventosya.data.model.Ticket
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

sealed class AdminHomeUiState {
    object Loading : AdminHomeUiState()
    data class Success(
        val events: List<Event> = emptyList(),
        val selectedEvent: Event? = null,
        val isPurchasing: Boolean = false
    ) : AdminHomeUiState()
    data class Error(val message: String) : AdminHomeUiState()
}

class AdminHomeViewModel : ViewModel() {

    var uiState by mutableStateOf<AdminHomeUiState>(AdminHomeUiState.Loading)
        private set

    // Para manejar eventos de un solo uso como el Snackbar
    private val _purchaseSuccessEvent = MutableStateFlow(false)
    val purchaseSuccessEvent: StateFlow<Boolean> = _purchaseSuccessEvent.asStateFlow()

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var eventsListener: ListenerRegistration? = null

    init {
        observeEvents()
    }

    private fun observeEvents() {
        uiState = AdminHomeUiState.Loading
        eventsListener = db.collection("events")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    uiState = AdminHomeUiState.Error(error.localizedMessage ?: "Error al cargar eventos")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val events = snapshot.toObjects(Event::class.java)
                    val currentState = uiState as? AdminHomeUiState.Success
                    uiState = AdminHomeUiState.Success(
                        events = events,
                        selectedEvent = events.find { it.id == currentState?.selectedEvent?.id } ?: currentState?.selectedEvent,
                        isPurchasing = currentState?.isPurchasing ?: false
                    )
                }
            }
    }

    fun selectEvent(event: Event) {
        val currentState = uiState as? AdminHomeUiState.Success
        if (currentState != null) {
            uiState = currentState.copy(selectedEvent = event)
        }
    }

    fun purchaseEvent(event: Event) {
        val user = auth.currentUser ?: return
        val currentState = uiState as? AdminHomeUiState.Success ?: return
        
        viewModelScope.launch {
            uiState = currentState.copy(isPurchasing = true)
            try {
                val ticketId = UUID.randomUUID().toString()
                val ticket = Ticket(
                    id = ticketId,
                    eventId = event.id,
                    eventTitle = event.title,
                    userId = user.uid,
                    userName = user.email ?: "Usuario",
                    purchaseDate = Timestamp.now(),
                    qrCodeData = "TICKET-$ticketId-${event.id}-${user.uid}",
                    status = "VALID"
                )
                
                db.collection("tickets").document(ticketId).set(ticket).await()
                
                // Disparar el evento de éxito
                _purchaseSuccessEvent.value = true
                // Resetear el estado de compra
                uiState = currentState.copy(isPurchasing = false)

            } catch (e: Exception) {
                // Actualizar la UI con el error
                val current = uiState as? AdminHomeUiState.Success
                if(current != null){
                    uiState = AdminHomeUiState.Error(e.localizedMessage ?: "Error en la compra")
                }
            }
        }
    }

    fun onPurchaseSuccessShown() {
        _purchaseSuccessEvent.value = false
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            try {
                db.collection("events").document(eventId).delete().await()
            } catch (e: Exception) { }
        }
    }

    override fun onCleared() {
        super.onCleared()
        eventsListener?.remove()
    }
}
