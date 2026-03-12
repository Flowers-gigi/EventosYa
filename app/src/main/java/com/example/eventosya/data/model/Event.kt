package com.example.eventosya.data.model

data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val date: String = "",
    val location: String = "",
    val price: Double = 0.0,
    val imageUrl: String = ""
)
