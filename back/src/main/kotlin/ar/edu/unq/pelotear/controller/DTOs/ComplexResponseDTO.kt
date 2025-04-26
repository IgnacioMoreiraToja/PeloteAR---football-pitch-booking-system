package ar.edu.unq.pelotear.controller.DTOs

data class ComplexResponseDTO(
    val id: Long?,
    val name: String,
    val address: String,
    val image: String,
    val telephone: String,
    val openingHours: String,
    val closingHours: String,
    val pitches: List<PitchDTO>,
)
