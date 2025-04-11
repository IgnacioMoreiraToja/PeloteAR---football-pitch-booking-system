package ar.edu.unq.pelotear.ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.configuration.JwtProperties
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import java.util.*

@Service
class TokenService(
    jwtProperties: JwtProperties
) {
    private val secretkey = Keys.hmacShaKeyFor(
        jwtProperties.key.toByteArray()
    )

    fun generate(
        userDetails: UserDetails,
        expirationDate: Date,
        additionalClaims: Map<String, Any> = emptyMap()
    ): String {
        return Jwts.builder()
            .claims()
            .subject(userDetails.username)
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

    fun extractNickname(token: String): String {
        return getAllClaims(token)
            .subject
    }

    fun isExpired(token: String): Boolean {
        return getAllClaims(token)
            .expiration
            .before(Date(System.currentTimeMillis()))
    }

    fun isValid(token: String, userDetails: UserDetails): Boolean {
        val nickname = extractNickname(token)
        return userDetails.username == nickname && !isExpired(token)

    }

}