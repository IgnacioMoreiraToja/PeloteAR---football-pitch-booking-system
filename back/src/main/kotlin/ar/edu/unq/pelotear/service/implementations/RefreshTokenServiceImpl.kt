package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.model.RefreshToken
import ar.edu.unq.pelotear.repositories.RefreshTokenRepository
import ar.edu.unq.pelotear.service.RefreshTokenService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
open class RefreshTokenServiceImpl(
    private val refreshTokenRepository: RefreshTokenRepository
): RefreshTokenService {

    override fun saveAndUpdate(token: String, refreshToken: RefreshToken) {
        refreshTokenRepository.deleteByToken(token)
        refreshTokenRepository.save(refreshToken)
    }

    override fun save(refreshToken: RefreshToken) {
        refreshTokenRepository.save(refreshToken)
    }

    override fun findByToken(token: String): RefreshToken? {
        return refreshTokenRepository.findByToken(token)
    }
}