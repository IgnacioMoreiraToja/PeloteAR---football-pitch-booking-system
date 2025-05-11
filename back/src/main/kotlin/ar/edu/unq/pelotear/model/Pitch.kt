package ar.edu.unq.pelotear.model

import ar.edu.unq.pelotear.controller.DTOs.ShiftDTO
import ar.edu.unq.pelotear.utils.generateShiftsWithDates
import ar.edu.unq.pelotear.utils.subtractShifts
import jakarta.persistence.*
import kotlin.collections.component1
import kotlin.collections.component2

@Entity
@Table(name = "pitch",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["complex_id", "name"])
    ])
class Pitch(

    @Id
    @GeneratedValue
    val id: Long? = null,

    var name: String = "",

    @Lob
    @Column(columnDefinition = "TEXT", nullable = false)
    var image: String = "",

    var playerCapacity: Int = 5,

    @Enumerated(EnumType.STRING)
    var surfaceType: Surface = Surface.OTHER,

    var isIndoor: Boolean = false,

    var price: Double = 0.0,

    var extraComments: String = "",

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complex_id", nullable = false)
    var complex: ComplexPostgres? = null,

    @OneToMany(mappedBy = "pitch", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val reservations: MutableList<Reservation> = mutableListOf()


) {
    init {
        require(price >= 0) { "Price must be non-negative" }
        require(playerCapacity in 5..11) { "Player capacity must be between 5 and 11" }
    }

    fun addReservation(reservation: Reservation) {
        reservation.pitch = this
        reservations.add(reservation)
    }

    fun removeReservation(reservation: Reservation) {
        reservation.pitch = null
        reservations.remove(reservation)
    }

    fun getAvailableShifts(): List<ShiftDTO> {
        val totalShifts = generateShiftsWithDates(this.complex!!.openingHours, this.complex!!.closingHours)

        val occupiedHours: List<ShiftDTO> = this.reservations
            .groupBy { it.date } // Agrupar las reservas por fecha
            .map { (date, reservationsForDate) ->
                val millis = date.time // Convertir la fecha a milisegundos
                val occupiedTimes = reservationsForDate.map { it.reservation_hour }.sorted()

                ShiftDTO(
                    date = millis,
                    shifts = occupiedTimes
                )
            }

        return subtractShifts(totalShifts, occupiedHours)
    }

}

