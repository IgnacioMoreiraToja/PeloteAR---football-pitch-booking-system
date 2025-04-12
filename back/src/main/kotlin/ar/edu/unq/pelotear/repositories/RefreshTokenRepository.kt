package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.RefreshToken
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface RefreshTokenRepository : JpaRepository<RefreshToken, String> {
    fun findByToken(token: String): RefreshToken?
    fun deleteByToken(token: String): Long
    fun deleteByExpirationDateBefore(date: Instant): Long

}
