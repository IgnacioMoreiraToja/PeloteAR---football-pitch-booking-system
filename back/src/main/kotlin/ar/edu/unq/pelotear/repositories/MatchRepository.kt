package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.controller.DTOs.StatsDTO
import ar.edu.unq.pelotear.model.Match
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface MatchRepository : JpaRepository<Match, Long> {
    fun existsByReservationId(reservationId: Long): Boolean

    @Query
        ("SELECT new ar.edu.unq.pelotear.controller.DTOs.StatsDTO(:userId, SUM(m.goals), SUM(m.assists), COUNT(m), SUM(CASE WHEN m.localTeamGoals > m.visitorTeamGoals then 1 END), SUM(CASE WHEN m.visitorTeamGoals > m.localTeamGoals then 1 END), 'undefined') FROM Match m WHERE m.reservation.reservationOwner.id = :userId")
    fun getStatsByUserId(userId: Long): StatsDTO?

    @Query("SELECT m.reservation.pitch.complex.name FROM Match m WHERE m.reservation.reservationOwner.id = :userId GROUP BY m.reservation.pitch.complex.name ORDER BY COUNT(m) DESC LIMIT 1")
    fun getFavoriteComplexNameByUserId(userId: Long): String?

}