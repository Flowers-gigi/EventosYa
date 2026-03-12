package com.example.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Event
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class CreateEventUiState(
    val title: String = "",
    val description: String = "",
    val date: String = "",
    val location: String = "",
    val price: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class CreateEventViewModel : ViewModel() {
    var uiState by mutableStateOf(CreateEventUiState())
        private set

    private val db = FirebaseFirestore.getInstance()

    fun onTitleChange(value: String) { uiState = uiState.copy(title = value) }
    fun onDescriptionChange(value: String) { uiState = uiState.copy(description = value) }
    fun onDateChange(value: String) { uiState = uiState.copy(date = value) }
    fun onLocationChange(value: String) { uiState = uiState.copy(location = value) }
    fun onPriceChange(value: String) { uiState = uiState.copy(price = value) }

    fun createEvent() {
        val title = uiState.title.trim()
        val description = uiState.description.trim()
        val date = uiState.date.trim()
        val location = uiState.location.trim()
        val price = uiState.price.toDoubleOrNull() ?: 0.0

        if (title.isEmpty() || date.isEmpty() || location.isEmpty()) {
            uiState = uiState.copy(errorMessage = "Por favor completa los campos obligatorios")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val id = UUID.randomUUID().toString()
                val event = Event(
                    id = id,
                    title = title,
                    description = description,
                    date = date,
                    location = location,
                    price = price
                )
                db.collection("events").document(id).set(event).await()
                uiState = uiState.copy(isLoading = false, isSuccess = true)
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, errorMessage = e.localizedMessage ?: "Error al crear el evento")
            }
        }
    }
}
