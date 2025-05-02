package ar.edu.unq.pelotear.model

import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(name = "matches")
class Match(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User? = null,

    val date: LocalDate,

    val seat: String,

    val goals: Int,

    val assists: Int,

    val localTeamGoals: Int,

    val visitorTeamGoals: Int
)

{
    init {
        require(goals <= localTeamGoals) { "Goals must be less than or equal to the local team goals" }
        require(assists <= localTeamGoals) { "Assists must be less than or equal to the local team goals" }
    }
}