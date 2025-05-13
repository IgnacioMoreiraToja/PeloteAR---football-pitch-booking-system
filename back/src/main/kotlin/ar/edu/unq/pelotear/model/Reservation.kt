package ar.edu.unq.pelotear.model

import jakarta.persistence.*
import java.util.Date

@Entity
@Table(name = "reservation",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["reservation_hour", "date", "pitch_id"])
    ]
)
class Reservation(

    @Id
    @GeneratedValue
    val id: Long? = null,
    var reservationHour: String = "",

    var date: Date = Date(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    var reservationOwner: User? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pitch_id")
    var pitch: Pitch? = null,

    @OneToOne(mappedBy = "reservation", fetch = FetchType.LAZY)
    var match: Match? = null,

    )
{
    fun assignMatch(match: Match) {
        this.match = match
    }
}