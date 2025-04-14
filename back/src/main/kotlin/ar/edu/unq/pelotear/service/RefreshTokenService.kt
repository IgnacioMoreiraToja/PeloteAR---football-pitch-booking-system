package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.model.RefreshToken

interface RefreshTokenService {
    fun save(refreshToken: RefreshToken)
    fun findByFirstByToken(token: String): RefreshToken?
}