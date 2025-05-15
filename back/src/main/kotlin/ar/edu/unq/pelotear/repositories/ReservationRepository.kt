package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.Reservation
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface ReservationRepository : JpaRepository<Reservation, Long> {

    fun findAllByReservationOwnerId(reservationOwnerId: Long): List<Reservation>

    @Query
        ("SELECT r FROM Reservation r WHERE r.id = :reservationId AND (r.pitch.complex.owner.id = :reservationOwnerId OR r.reservationOwner.id = :reservationOwnerId)")
    fun findByIdAndReservationOwnerIdOrComplexOwnerId(reservationId: Long, reservationOwnerId: Long): Optional<Reservation>


    fun existsByReservationOwnerIdAndDateAndReservationHour(reservationOwnerId: Long, reservationDate: Date, reservationHour: String): Boolean
    fun existsByPitchIdAndDateAndReservationHour(pitchId: Long, reservationDate: Date, reservationHour: String): Boolean

    @Query
        ("SELECT r FROM Reservation r WHERE r.pitch.complex.id = :seatId AND r.pitch.id = :fieldId")
    fun findAllBySeatIdAndFieldId(seatId: Long, fieldId: Long): List<Reservation>

    fun findByIdAndReservationOwnerId(reservationId: Long, reservationOwnerId: Long): Optional<Reservation>
}
