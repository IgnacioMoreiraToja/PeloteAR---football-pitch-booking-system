package ar.edu.unq.pelotear.service.implementations
import ar.edu.unq.pelotear.model.Match
import ar.edu.unq.pelotear.repositories.MatchRepository
import ar.edu.unq.pelotear.service.MatchService
import ar.edu.unq.pelotear.controller.DTOs.MatchRequestDTO
import ar.edu.unq.pelotear.controller.DTOs.MatchResponseDTO
import ar.edu.unq.pelotear.controller.DTOs.UserDTO
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.repositories.UserRepository
import ar.edu.unq.pelotear.service.UserService
import jakarta.transaction.Transactional
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service

@Service
@Transactional
open class MatchServiceImpl(
    private val matchRepository: MatchRepository,
    private val userService: UserService,
    private val userRepository: UserRepository,
): MatchService {

    override fun createMatch(
        matchRequestDTO: MatchRequestDTO,
        userDetails: UserDetails,
    ): MatchResponseDTO {
        val user = userService.findByNickname(userDetails.username)
        val match = matchRequestDTO.toModel(user)

        val savedPostgresMatch = matchRepository.save(match)
        user.addMatch(match)
        userRepository.save(user)
        return savedPostgresMatch.toResponseDTO()
    }


    private fun MatchRequestDTO.toModel(user: User): Match =
        Match(
            date = this.date,
            seat = this.seat,
            goals = this.goals,
            assists = this.assists,
            localTeamGoals = this.localTeamGoals,
            visitorTeamGoals = this.visitorTeamGoals,
            player = user
        )

    private fun Match.toResponseDTO(): MatchResponseDTO {
        return MatchResponseDTO(
            id = this.id,
            user = this.player?.toDTO(),
            date = this.date,
            seat = this.seat,
            goals = this.goals,
            assists = this.assists,
            localTeamGoals = this.localTeamGoals,
            visitorTeamGoals = this.visitorTeamGoals
        )
    }

    fun User.toDTO(): UserDTO {
        return UserDTO(
            id = this.id,
            name = this.name,
            email = this.email
        )
    }
}