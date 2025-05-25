package ar.edu.unq.pelotear.controller.DTOs

data class UpdateComplexDTO(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val telephone: String,
    val openingHours: String,
    val closingHours: String
)