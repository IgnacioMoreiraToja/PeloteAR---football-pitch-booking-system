package ar.edu.unq.pelotear.controller.DTOs

import java.util.*


data class ReservationRequestDTO(
    var date: Date,
    var hour: String,
    var seatID: Long,
    var fieldID: Long
)