package ar.edu.unq.pelotear.controller.DTOs

import java.time.LocalTime

data class ComplexResponseDTO(
    val id: Long?,
    val name: String,
    val address: String,
    val image: String,
    val telephone: String,
    val openingHours: LocalTime,
    val closingHours: LocalTime
)
