package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.controller.DTOs.*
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
        val pitch = pitchService.findByIdAndComplexId(reservationRequestDTO.pitchID.toLong(), reservationRequestDTO.seatID.toLong())
        val shift = reservationRequestDTO.toModel(user, pitch)

        val savedPostgresReservation = reservationRepository.save(shift)
        user.addReservation(shift)
        userRepository.save(user)
        pitch.addReservation(shift)
        pitchRepository.save(pitch)

        return savedPostgresReservation.toResponseDTO()

    }

    fun ReservationRequestDTO.toModel(user: User, pitch: Pitch): Reservation {
        return Reservation(
            date = this.date,
            hour = this.hour,
            reservationOwner = user,
            pitch = pitch
        )
    }

    private fun Reservation.toResponseDTO(): ReservationResponseDTO {
        return ReservationResponseDTO(
            id = this.id!!,
            hour = this.hour,
            date = this.date,
            reservationOwner =  UserDTO.fromModel(this.reservationOwner!!),
            pitch = PitchDTO.fromModel(this.pitch!!)
        )
    }
}
