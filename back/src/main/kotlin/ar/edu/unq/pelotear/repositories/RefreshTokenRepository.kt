package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.RefreshToken
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface RefreshTokenRepository : JpaRepository<RefreshToken, String> {

    fun findFirstByTokenOrderByIdDesc(token: String): RefreshToken?
    fun deleteByExpirationDateBefore(date: Instant): Long

}
