package ar.edu.unq.pelotear.configuration

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("jwt")
data class JwtProperties(
    @Value("\${jwt.key}") val key: String,
    @Value("\${jwt.accessTokenExpiration}")val accessTokenExpiration: Long,
    @Value("\${jwt.refreshTokenExpiration}") val refreshTokenExpiration: Long
)
