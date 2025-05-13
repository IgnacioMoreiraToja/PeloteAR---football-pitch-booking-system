package ar.edu.unq.pelotear.controller.DTOs

class StatsDTO (
    val userId: Long,
    val goals: Long,
    val assists: Long,
    val matchesPlayed: Long,
    val matchesWon: Long,
    val matchesLost: Long,
    val favoriteComplexName: String? = "No tienes un complejo favorito"
)