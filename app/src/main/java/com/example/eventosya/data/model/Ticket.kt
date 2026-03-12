package com.example.eventosya.data.model

import com.google.firebase.Timestamp

data class Ticket(
    val id: String = "",
    val eventId: String = "",
    val eventTitle: String = "",
    val userId: String = "",
    val userName: String = "",
    val purchaseDate: Timestamp = Timestamp.now(),
    val qrCodeData: String = "",
    val status: String = "VALID", // VALID, USED, CANCELLED
    val walletObjectId: String = "" // ID vinculado a Google Wallet
)
