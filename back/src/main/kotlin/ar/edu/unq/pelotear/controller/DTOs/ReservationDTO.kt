package ar.edu.unq.pelotear.controller.DTOs

import ar.edu.unq.pelotear.model.Reservation
import java.util.*

data class ReservationDTO(
    val id: Long,
    val hour: String,
    val date: Date,
    val pitch: SimplePitchDTO,
    val complex: SimpleComplexDTO,
    val wasPlayed: Boolean,
    val reservationOwnerName: String
)  {companion object {
    fun fromModel(reservation: Reservation): ReservationDTO {
        return ReservationDTO(
            id = reservation.id!!,
            hour = reservation.reservationHour,
            date = reservation.date,
            pitch = SimplePitchDTO.fromModel(reservation.pitch!!),
            complex = SimpleComplexDTO.fromModel(reservation.pitch!!.complex!!),
            wasPlayed = reservation.match != null,
            reservationOwnerName = reservation.reservationOwner!!.nickname
        )
    }
}}