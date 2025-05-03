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
@Table(name = "matches")
class Match(

    @Id
    @GeneratedValue
    val id: Long? = null,

    var date: Date = Date(),

    var seat: String = "",

    var goals: Int = 0,

    var assists: Int = 0,

    var localTeamGoals: Int = 0,

    var visitorTeamGoals: Int = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    var player: User? = null,

    )