package ar.edu.unq.pelotear.controller.DTOs

import java.util.*

data class ReservationDTO(
    val id: Long,
    val hour: String,
    val date: Date,
    val pitch: SimplePitchDTO,
    val complex: SimpleComplexDTO
)