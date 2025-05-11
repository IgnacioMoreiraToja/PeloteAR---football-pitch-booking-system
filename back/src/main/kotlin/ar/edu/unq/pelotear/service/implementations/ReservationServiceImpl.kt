package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.controller.DTOs.*
import ar.edu.unq.pelotear.model.ComplexPostgres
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
        val pitch = pitchService.findByIdAndComplexId(reservationRequestDTO.fieldID.toLong(), reservationRequestDTO.seatID.toLong())
        val shift = reservationRequestDTO.toModel(user, pitch)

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
        val reservationsDTOs = reservations.map { reservation -> reservation.toDTO() }

        return reservationsDTOs
    }

    private fun ReservationRequestDTO.toModel(user: User, pitch: Pitch): Reservation {
        return Reservation(
            date = this.date,
            reservation_hour = this.hour,
            reservationOwner = user,
            pitch = pitch
        )
    }

    private fun Reservation.toResponseDTO(): ReservationResponseDTO {
        return ReservationResponseDTO(
            hours = listOf(this.reservation_hour),
            date = this.date,
        )
    }

    private fun Reservation.toDTO(): ReservationDTO {
        return ReservationDTO(
            id = this.id!!,
            hour = this.reservation_hour,
            date = this.date,
            pitch = this.pitch!!.toSimpleDTO(),
            complex = this.pitch!!.complex!!.toSimpleDTO()
        )
    }

    private fun User.toDTO(): UserDTO {
        return UserDTO(
            id = this.id,
            name = this.name,
            email = this.email
        )
    }

    private fun Pitch.toSimpleDTO(): SimplePitchDTO {
        return SimplePitchDTO(
            id = this.id!!,
            name = this.name,
        )
    }

    private fun ComplexPostgres.toSimpleDTO(): SimpleComplexDTO {
        return SimpleComplexDTO(
            id = this.id!!,
            name = this.name,
            address = this.address
        )
    }
}
