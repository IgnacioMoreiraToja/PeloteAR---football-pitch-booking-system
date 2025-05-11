package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.Reservation
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ReservationRepository : JpaRepository<Reservation, Long> {

    fun findAllByReservationOwnerId(reservationOwnerId: Long): List<Reservation>
}
