package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.Match
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface MatchRepository : JpaRepository<Match, Long> {
    fun existsByReservationId(reservationId: Long): Boolean
}