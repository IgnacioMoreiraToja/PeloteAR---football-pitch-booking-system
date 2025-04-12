package ar.edu.unq.pelotear.ar.edu.unq.pelotear.utils

import ar.edu.unq.pelotear.repositories.RefreshTokenRepository
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class RefreshTokenCleaner(
    private val refreshTokenRepository: RefreshTokenRepository
) {

    // Corre cada 12 horas (puede ajustarse)
    @Scheduled(cron = "0 0 */12 * * *")
    fun removeExpiredTokens() {
        val now = Instant.now()
        val deletedCount = refreshTokenRepository.deleteByExpirationDateBefore(now)
        println("Limpieza de tokens: $deletedCount tokens expirados eliminados")
    }
}
