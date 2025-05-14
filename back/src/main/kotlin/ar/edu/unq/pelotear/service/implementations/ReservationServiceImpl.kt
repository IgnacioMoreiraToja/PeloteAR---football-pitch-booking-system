package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores.DuplicatedReservationException
import ar.edu.unq.pelotear.controller.DTOs.*
import ar.edu.unq.pelotear.errores.ForbiddenToCancelReservation
import ar.edu.unq.pelotear.errores.ReservationNotFoundException
import ar.edu.unq.pelotear.model.Pitch
import ar.edu.unq.pelotear.model.Reservation
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.repositories.PitchRepository
import ar.edu.unq.pelotear.repositories.ReservationRepository
import ar.edu.unq.pelotear.repositories.UserRepository
import ar.edu.unq.pelotear.service.PitchService
import ar.edu.unq.pelotear.service.ReservationService
import ar.edu.unq.pelotear.service.UserService
import jakarta.transaction.Transactional
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

@Service
@Transactional
open class ReservationServiceImpl(
    private val reservationRepository: ReservationRepository,
    private val userService: UserService,
    private val pitchService: PitchService,
    private val pitchRepository: PitchRepository,
    private val userRepository: UserRepository
) : ReservationService {

    override fun createReservation(
        reservationRequestDTO: ReservationRequestDTO,
        userDetails: UserDetails
    ): ReservationResponseDTO {

        val user = userService.findByNickname(userDetails.username)
        val pitch = pitchService.findByIdAndComplexId(reservationRequestDTO.fieldID, reservationRequestDTO.seatID)
        val shift = reservationRequestDTO.toModel(user, pitch)

        validateDuplicatedTimeForReservation(user, reservationRequestDTO)
        validateDuplicatedReservationForDifferentUsers(reservationRequestDTO)
        val savedPostgresReservation = reservationRepository.save(shift)

        user.addReservation(shift)
        userRepository.save(user)
        pitch.addReservation(shift)
        pitchRepository.save(pitch)

        return savedPostgresReservation.toResponseDTO()

    }

    override fun getAllShiftsFromUser(userDetails: UserDetails): List<ReservationDTO> {
        val user = userService.findByNickname(userDetails.username)
        val reservations = reservationRepository.findAllByReservationOwnerId(user.id!!)
        val reservationsDTOs = reservations.map { reservation -> ReservationDTO.fromModel(reservation) }

        return reservationsDTOs
    }

    override fun findByIdAndUserId(reservationId: Long, userId: Long): Reservation {
        return reservationRepository.findByIdAndReservationOwnerId(reservationId, userId)
            .orElseThrow{ ReservationNotFoundException() }
    }

    override fun deleteReservationById(reservationId: Long, userDetails: UserDetails): ReservationDTO {
        val user = userService.findByNickname(userDetails.username)
        val reservation = this.findByIdAndUserId(reservationId, user.id!!)
        this.validateThereIsTimeToDelete(reservation)
        reservationRepository.deleteById(reservationId)
        reservation.pitch?.removeReservation(reservation)
        pitchRepository.save(reservation.pitch!!)
        user.removeReservation(reservation)
        userRepository.save(user)
        return ReservationDTO.fromModel(reservation)
    }

    private fun validateThereIsTimeToDelete(reservation: Reservation) {
        val currentTimeWith3HoursLimit = LocalDateTime.now().plusHours(3)
        val reservationDate = reservation.date.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        val reservationHour = LocalTime.parse(reservation.reservationHour)
        val reservationDateTime = LocalDateTime.of(reservationDate, reservationHour)

        if (currentTimeWith3HoursLimit.isBefore(reservationDateTime)) {
            throw ForbiddenToCancelReservation()
        }
    }



    private fun ReservationRequestDTO.toModel(user: User, pitch: Pitch): Reservation {
        return Reservation(
            date = this.date,
            reservationHour = this.hour,
            reservationOwner = user,
            pitch = pitch
        )
    }

    private fun validateDuplicatedTimeForReservation(user: User, reservationRequestDTO: ReservationRequestDTO) {
        if (reservationRepository.existsByReservationOwnerIdAndDateAndReservationHour(user.id!!, reservationRequestDTO.date, reservationRequestDTO.hour)) {
            throw DuplicatedReservationException()
        }
    }

    private fun validateDuplicatedReservationForDifferentUsers(reservationRequestDTO: ReservationRequestDTO) {
        if (reservationRepository.existsByPitchIdAndDateAndReservationHour(reservationRequestDTO.fieldID, reservationRequestDTO.date, reservationRequestDTO.hour)) {
            throw DuplicatedReservationException()
        }
    }

    private fun Reservation.toResponseDTO(): ReservationResponseDTO {
        return ReservationResponseDTO(
            hours = listOf(this.reservationHour),
            date = this.date,
        )
    }
}
