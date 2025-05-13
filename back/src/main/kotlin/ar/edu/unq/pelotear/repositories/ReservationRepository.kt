package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.Reservation
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface ReservationRepository : JpaRepository<Reservation, Long> {

    fun findAllByReservationOwnerId(reservationOwnerId: Long): List<Reservation>
    fun findByIdAndReservationOwnerId(reservationId: Long, reservationOwnerId: Long): Optional<Reservation>
    fun existsByReservationOwnerIdAndDateAndReservationHour(reservationOwnerId: Long, reservationDate: Date, reservationHour: String): Boolean
    fun existsByPitchIdAndDateAndReservationHour(pitchId: Long, reservationDate: Date, reservationHour: String): Boolean
}
