package ar.edu.unq.pelotear.controller.DTOs


data class ComplexDTO(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val telephone: String,
    val openingHours: String,
    val closingHours: String
)