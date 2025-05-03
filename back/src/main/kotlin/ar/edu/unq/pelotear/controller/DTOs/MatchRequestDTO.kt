package ar.edu.unq.pelotear.controller.DTOs

import java.util.Date

data class MatchRequestDTO(
    var date: Date,
    val seat: String,
    val goals: Int,
    val assists: Int,
    val localTeamGoals: Int,
    val visitorTeamGoals: Int
)