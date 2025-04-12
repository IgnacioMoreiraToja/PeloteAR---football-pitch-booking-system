package ar.edu.unq.pelotear.service

import org.springframework.security.core.userdetails.UserDetails
import java.util.*

interface TokenService {
    fun generate(
        nickname: String,
        expirationDate: Date,
        additionalClaims: Map<String, Any> = emptyMap()
    ): String
    fun extractNickname(token: String): String
    fun isExpired(token: String): Boolean
    fun isValid(token: String, userDetails: UserDetails): Boolean
}