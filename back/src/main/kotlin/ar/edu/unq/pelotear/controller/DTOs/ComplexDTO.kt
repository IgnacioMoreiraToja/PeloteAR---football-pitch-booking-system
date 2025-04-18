package ar.edu.unq.pelotear.controller.DTOs

import java.time.LocalTime

data class ComplexDTO(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val telephone: String,
    val openingHours: LocalTime,
    val closingHours: LocalTime
)