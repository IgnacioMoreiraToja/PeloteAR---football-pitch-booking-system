package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.controller.DTOs.ReservationDTO
import ar.edu.unq.pelotear.controller.DTOs.ReservationRequestDTO
import ar.edu.unq.pelotear.controller.DTOs.ReservationResponseDTO
import ar.edu.unq.pelotear.model.Reservation
import org.springframework.security.core.userdetails.UserDetails

interface ReservationService {
    fun createReservation(reservationRequestDTO: ReservationRequestDTO, userDetails: UserDetails): ReservationResponseDTO
    fun getAllShiftsFromUser(userDetails: UserDetails): List<ReservationDTO>
    fun findByIdAndUserId(reservationId: Long, userId: Long): Reservation
    fun findByIdAndUserIdOrComplexOwnerId(reservationId: Long, userId: Long): Reservation
    fun deleteReservationById(reservationId: Long, userDetails: UserDetails): List<ReservationDTO>
    fun getAllShiftsFromOwnerBySeatAndFieldFor7Days(userDetails: UserDetails, seatId: Long, fieldId: Long): List<ReservationDTO>
}