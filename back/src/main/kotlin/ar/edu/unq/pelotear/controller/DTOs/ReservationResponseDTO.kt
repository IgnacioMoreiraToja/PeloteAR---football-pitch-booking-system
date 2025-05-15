package ar.edu.unq.pelotear.controller.DTOs

import java.util.*

data class ReservationResponseDTO(
    val id: Long,
    val date: Date,
    val hours: List<String>
)