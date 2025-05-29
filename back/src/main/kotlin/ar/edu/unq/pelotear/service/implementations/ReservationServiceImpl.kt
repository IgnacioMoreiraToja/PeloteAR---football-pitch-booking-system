package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.EmailSenderService
import ar.edu.unq.pelotear.errores.DuplicatedReservationException
import ar.edu.unq.pelotear.errores.ReservationNotAvailableException
import ar.edu.unq.pelotear.controller.DTOs.*
import ar.edu.unq.pelotear.errores.ForbiddenToCancelReservation
import ar.edu.unq.pelotear.errores.ReservationNotFoundException
import ar.edu.unq.pelotear.model.Pitch
import ar.edu.unq.pelotear.model.Reservation
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.repositories.ReservationRepository
import ar.edu.unq.pelotear.service.PitchService
import ar.edu.unq.pelotear.service.ReservationService
import ar.edu.unq.pelotear.service.UserService
import ar.edu.unq.pelotear.utils.getHTML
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
    private val emailSenderServiceImpl: EmailSenderService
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
        pitch.addReservation(shift)

        handleCreatingReservation(shift, pitch)

        return savedPostgresReservation.toResponseDTO()

    }

    override fun getAllShiftsFromUser(userDetails: UserDetails): List<ReservationDTO> {
        val user = userService.findByNickname(userDetails.username)
        val reservations = reservationRepository.findAllByReservationOwnerId(user.id!!)
        val reservationsDTOs = reservations.map { reservation -> ReservationDTO.fromModel(reservation) }

        return reservationsDTOs
    }

    override fun getAllShiftsFromOwnerBySeatAndFieldFor7Days(userDetails: UserDetails, seatId: Long, fieldId: Long): List<ReservationDTO> {
        val user = userService.findByNickname(userDetails.username)
        val reservations = reservationRepository.findAllBySeatIdAndFieldId(seatId, fieldId)
        val reservationsForSevenDays = this.filterReservationsForSevenDays(reservations)
        val reservationsDTOs = reservationsForSevenDays.map { res -> ReservationDTO.fromModel(res) }
        return reservationsDTOs
    }


    override fun findByIdAndUserIdOrComplexOwnerId(reservationId: Long, userId: Long): Reservation {
        return reservationRepository.findByIdAndReservationOwnerIdOrComplexOwnerId(reservationId, userId)
            .orElseThrow{ ReservationNotFoundException() }
    }

    override fun findByIdAndUserId(reservationId: Long, userId: Long): Reservation {
        return reservationRepository.findByIdAndReservationOwnerId(reservationId, userId)
            .orElseThrow{ ReservationNotFoundException() }
    }

    override fun deleteReservationById(reservationId: Long, userDetails: UserDetails): List<ReservationDTO> {
        val user = userService.findByNickname(userDetails.username)
        val reservation = this.findByIdAndUserIdOrComplexOwnerId(reservationId, user.id!!)
        val pitch = pitchService.findByIdAndComplexId(reservation.pitch?.id!!, reservation.pitch?.complex?.id!!)

        this.validateThereIsTimeToDelete(reservation)
        reservationRepository.deleteById(reservationId)
        handleSendCancelReservationEmail(reservation, pitch)

        pitch.removeReservation(reservation)
        user.removeReservation(reservation)
        val reservations = reservationRepository.findAllByReservationOwnerId(user.id)
        val reservationsDTOs = reservations.map { res -> ReservationDTO.fromModel(res) }

        return reservationsDTOs
    }

    private fun validateThereIsTimeToDelete(reservation: Reservation) {
        val reservationDate = reservation.date.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        val reservationHour = LocalTime.parse(reservation.reservationHour)
        val reservationDateTime = LocalDateTime.of(reservationDate, reservationHour)

        if (reservationDateTime.isBefore(LocalDateTime.now().plusHours(3))) {
            throw ForbiddenToCancelReservation()
        }
    }

    private fun filterReservationsForSevenDays(reservations: List<Reservation>): List<Reservation> {
        val currentLocalDateTime = LocalDateTime.now()
        val sevenDaysLater = currentLocalDateTime.plusDays(7)

        return reservations.filter { reservation ->
            val reservationDate = reservation.date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
            val reservationHour = LocalTime.parse(reservation.reservationHour)
            val reservationDateTime = LocalDateTime.of(reservationDate, reservationHour)

            reservationDateTime.isAfter(currentLocalDateTime) && reservationDateTime.isBefore(sevenDaysLater)
        }
    }

    private fun handleSendCancelReservationEmail(reservation: Reservation, pitch: Pitch) {
        val hour = reservation.reservationHour
        val pitchName = pitch.name
        val date = reservation.date.toString()
        val complexName = pitch.complex!!.name
        val userEmail = reservation.reservationOwner!!.email
        val pitchOwnerEmail = pitch.complex!!.owner!!.email

        val ownerText = "La reserva en tu cancha $pitchName en la sede $complexName a las $hour ha sido cancelada! El turno fue ofrecido a los usuarios"
        val userText = "Tu reserva en la cancah $pitchName en la sede $complexName a las $hour ha sido cancelada."
        val htmlOwner: String = getHTML(date, hour, ownerText)
        val htmlUser = getHTML(date, hour, userText)
        emailSenderServiceImpl.sendEmail("Reserva cancelada!", htmlOwner, pitchOwnerEmail)
        emailSenderServiceImpl.sendEmail("Reserva cancelada!", htmlUser, userEmail)
    }

    private fun handleCreatingReservation(reservation: Reservation, pitch: Pitch) {
        val hour = reservation.reservationHour
        val username = reservation.reservationOwner!!.nickname
        val pitchName = pitch.name
        val complexName = pitch.complex!!.name
        val date = reservation.date.toString()
        val userEmail = reservation.reservationOwner!!.email
        val pitchOwnerEmail = pitch.complex!!.owner!!.email

        val ownerText = "El usuario ${username} ha hecho una reserva para la sede ${complexName}, en la cancha ${pitchName}. Lo podes ver en Agenda!"
        val userText = "Has reservado correctamente en la sede ${complexName}, en su cancha ${pitchName} a las ${hour}. Lo podes ver desde Mis reservas!"
        val htmlOwner: String = getHTML(date, hour, ownerText)
        val htmlUser = getHTML(date, hour, userText)
        emailSenderServiceImpl.sendEmail("Cancha alquilada!", htmlOwner, pitchOwnerEmail)
        emailSenderServiceImpl.sendEmail("Cancha alquilada!", htmlUser, userEmail)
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
            throw ReservationNotAvailableException()
        }
    }

    private fun Reservation.toResponseDTO(): ReservationResponseDTO {
        return ReservationResponseDTO(
            id = this.id!!,
            hours = listOf(this.reservationHour),
            date = this.date,
        )
    }
}
