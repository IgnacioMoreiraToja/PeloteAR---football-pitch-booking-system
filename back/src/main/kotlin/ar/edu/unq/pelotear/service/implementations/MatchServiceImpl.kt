package ar.edu.unq.pelotear.service.impl

import MatchService
import ar.edu.unq.pelotear.model.Match
import ar.edu.unq.pelotear.repository.MatchRepository
import org.springframework.stereotype.Service

@Service
class MatchServiceImpl(private val matchRepository: MatchRepository) : MatchService {

    override fun createMatch(match: Match): Match {
        return matchRepository.save(match)
    }

    override fun getAllMatches(): List<Match> {
        return matchRepository.findAll()
    }
}