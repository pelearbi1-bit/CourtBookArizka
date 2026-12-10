package com.arizka.courtbook


data class Booking(
    val bookingId: String = "",
    val userEmail: String = "",
    val customerName: String = "",
    val courtType: String = "",
    val durationHours: Int = 1,
    val extraEquipment: String = "",
    val paymentMethod: String = "",
    val totalPrice: Int = 0
)