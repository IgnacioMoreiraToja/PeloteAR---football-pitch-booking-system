import ar.edu.unq.pelotear.model.Match
import java.time.LocalDate

 class MatchDTO(
    val id: Long,
    val userId: Long,
    val date: LocalDate,
    val seat: String,
    val goals: Int,
    val assists: Int,
    val localTeamGoals: Int,
    val visitorTeamGoals: Int
) {
    companion object {
        fun fromModel(match: Match): MatchDTO {
            return MatchDTO(
                id = match.id!!,
                userId = match.user!!.id!!,
                date = match.date,
                seat = match.seat,
                goals = match.goals,
                assists = match.assists,
                localTeamGoals = match.localTeamGoals,
                visitorTeamGoals = match.visitorTeamGoals
            )
        }
    }
}