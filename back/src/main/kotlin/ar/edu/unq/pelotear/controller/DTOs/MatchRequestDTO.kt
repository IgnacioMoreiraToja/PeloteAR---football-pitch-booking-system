package ar.edu.unq.pelotear.controller.DTOs

import java.time.LocalDate

class MatchRequestDTO(
    val userId: Long,
    val date: LocalDate,
    val seat: String,
    val goals: Int,
    val assists: Int,
    val localTeamGoals: Int,
    val visitorTeamGoals: Int
)