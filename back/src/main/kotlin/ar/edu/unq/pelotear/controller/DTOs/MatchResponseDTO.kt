package ar.edu.unq.pelotear.controller.DTOs



data class MatchResponseDTO(
    val id: Long?,
    val reservation: ReservationDTO,
    val goals: Int,
    val assists: Int,
    val localTeamGoals: Int,
    val visitorTeamGoals: Int,
)