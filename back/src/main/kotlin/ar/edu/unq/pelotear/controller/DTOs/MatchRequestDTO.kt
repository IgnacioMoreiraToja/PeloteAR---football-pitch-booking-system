package ar.edu.unq.pelotear.controller.DTOs


data class MatchRequestDTO(
    val turnId: Long,
    val goals: Int,
    val assists: Int,
    val localTeamGoals: Int,
    val visitorTeamGoals: Int
)