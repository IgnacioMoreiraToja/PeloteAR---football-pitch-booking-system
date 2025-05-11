package ar.edu.unq.pelotear.model

import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.util.Date

@Entity
@Table(name = "reservation")
class Reservation(

    @Id
    @GeneratedValue
    val id: Long? = null,
    var reservation_hour: String = "",

    var date: Date = Date(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    var reservationOwner: User? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pitch_id")
    var pitch: Pitch? = null,

    )