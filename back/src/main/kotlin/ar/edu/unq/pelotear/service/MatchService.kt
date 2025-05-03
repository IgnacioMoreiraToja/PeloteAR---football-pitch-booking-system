package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.controller.DTOs.MatchRequestDTO
import ar.edu.unq.pelotear.controller.DTOs.MatchResponseDTO
import org.springframework.security.core.userdetails.UserDetails

interface MatchService {
    fun createMatch(matchRequestDTO: MatchRequestDTO, userDetails: UserDetails): MatchResponseDTO
}