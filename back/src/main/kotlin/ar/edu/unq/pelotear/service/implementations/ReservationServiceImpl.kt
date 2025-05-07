package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.controller.DTOs.ReservationRequestDTO
import ar.edu.unq.pelotear.controller.DTOs.ReservationResponseDTO
import ar.edu.unq.pelotear.model.Reservation
import ar.edu.unq.pelotear.repositories.ReservationRepository
import ar.edu.unq.pelotear.repositories.UserRepository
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
    private val userRepository: UserRepository,
) : ReservationService {

    override fun createReservation(
        reservationRequestDTO: ReservationRequestDTO,
        userDetails: UserDetails
    ): ReservationResponseDTO {

        // Agregar la reserva a la lista de la cancha y del usuario
        // Persistir la reserva
        return ReservationResponseDTO(id = 1L) // TODO

    }

    fun ReservationRequestDTO.toModel(): Reservation {
        return Reservation() // TODO
    }
}
