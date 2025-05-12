package ar.edu.unq.pelotear.model

import jakarta.persistence.*

@Entity
@Table(name = "matches")
class Match(

    @Id
    @GeneratedValue
    val id: Long? = null,

    var goals: Int = 0,

    var assists: Int = 0,

    var localTeamGoals: Int = 0,

    var visitorTeamGoals: Int = 0,

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    var reservation: Reservation? = null,

    )