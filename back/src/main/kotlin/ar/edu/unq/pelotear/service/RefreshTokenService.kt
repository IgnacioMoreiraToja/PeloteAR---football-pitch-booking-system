package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.model.RefreshToken

interface RefreshTokenService {
    fun saveAndUpdate(token: String, refreshToken: RefreshToken)
    fun save(refreshToken: RefreshToken)
    fun findByToken(token: String): RefreshToken?
}