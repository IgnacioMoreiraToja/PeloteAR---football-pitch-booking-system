package ar.edu.unq.pelotear.service.implementations
import ar.edu.unq.pelotear.controller.DTOs.*
import ar.edu.unq.pelotear.errores.DuplicatedMatchRegisterException
import ar.edu.unq.pelotear.model.Match
import ar.edu.unq.pelotear.repositories.MatchRepository
import ar.edu.unq.pelotear.service.MatchService
import ar.edu.unq.pelotear.model.Reservation
import ar.edu.unq.pelotear.repositories.ReservationRepository
import ar.edu.unq.pelotear.service.ReservationService
import ar.edu.unq.pelotear.service.UserService
import jakarta.transaction.Transactional
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service

@Service
@Transactional
open class MatchServiceImpl(
    private val matchRepository: MatchRepository,
    private val userService: UserService,
    private val reservationService: ReservationService,
    private val reservationRepository: ReservationRepository,
): MatchService {

    override fun createMatch(
        matchRequestDTO: MatchRequestDTO,
        userDetails: UserDetails,
    ): MatchResponseDTO {
        val user = userService.findByNickname(userDetails.username)
        val reservation = reservationService.findByIdAndUserId(matchRequestDTO.turnId, user.id!!)
        val match = matchRequestDTO.toModel(reservation)

        validateDuplicatedMatch(matchRequestDTO)

        val savedPostgresMatch = matchRepository.save(match)

        reservation.assignMatch(match)
        reservationRepository.save(reservation)

        return savedPostgresMatch.toResponseDTO()
    }

    private fun validateDuplicatedMatch(matchRequestDTO: MatchRequestDTO) {
        if (matchRepository.existsByReservationId(matchRequestDTO.turnId)) {
            throw DuplicatedMatchRegisterException()
        }
    }


    private fun MatchRequestDTO.toModel(reservation: Reservation): Match =
        Match(
            goals = this.goals,
            assists = this.assists,
            localTeamGoals = this.localTeamGoals,
            visitorTeamGoals = this.visitorTeamGoals,
            reservation = reservation,
        )

    private fun Match.toResponseDTO(): MatchResponseDTO {
        return MatchResponseDTO(
            id = this.id,
            reservation = ReservationDTO.fromModel(this.reservation!!),
            goals = this.goals,
            assists = this.assists,
            localTeamGoals = this.localTeamGoals,
            visitorTeamGoals = this.visitorTeamGoals
        )
    }
}