package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.configuration.JwtProperties
import ar.edu.unq.pelotear.repositories.RefreshTokenRepository
import ar.edu.unq.pelotear.service.TokenService
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import java.util.*

@Service
open class TokenServiceImpl(
    private val jwtProperties: JwtProperties,
): TokenService {
    private val secretkey = Keys.hmacShaKeyFor(
        jwtProperties.key.toByteArray()
    )

    override fun generate(
        nickname: String,
        expirationDate: Date,
        additionalClaims: Map<String, Any>
    ): String {
        return Jwts.builder()
            .claims()
            .subject(nickname)
            .issuedAt(Date(System.currentTimeMillis()))
            .expiration(expirationDate)
            .add(additionalClaims)
            .and()
            .signWith(secretkey)
            .compact()
    }


    private fun getAllClaims(token: String): Claims {
        val parser = Jwts.parser()
            .verifyWith(secretkey)
            .build()

        return parser
            .parseSignedClaims(token)
            .payload
    }

    override fun extractNickname(token: String): String {
        return getAllClaims(token)
            .subject
    }

    override fun isExpired(token: String): Boolean {
        return getAllClaims(token)
            .expiration
            .before(Date(System.currentTimeMillis()))
    }

    override fun isValid(token: String, userDetails: UserDetails): Boolean {
        val nickname = extractNickname(token)
        return userDetails.username == nickname && !isExpired(token)
    }
}