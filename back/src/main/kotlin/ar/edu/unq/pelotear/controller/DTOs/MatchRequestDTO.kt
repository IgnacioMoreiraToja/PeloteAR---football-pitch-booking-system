package ar.edu.unq.pelotear.controller.DTOs


data class MatchRequestDTO(
    val reservationId: Long,
    val goals: Int,
    val assists: Int,
    val localTeamGoals: Int,
    val visitorTeamGoals: Int
)