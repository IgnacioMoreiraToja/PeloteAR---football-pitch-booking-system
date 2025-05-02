import ar.edu.unq.pelotear.model.Match

interface MatchService {
    fun createMatch(match: Match): Match
    fun getAllMatches(): List<Match>
}