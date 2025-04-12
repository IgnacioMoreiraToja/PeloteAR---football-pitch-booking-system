package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.configuration.JwtProperties
import ar.edu.unq.pelotear.controller.DTOs.LoginUserDTO
import ar.edu.unq.pelotear.errores.InvalidRefreshTokenException
import ar.edu.unq.pelotear.model.RefreshToken
import ar.edu.unq.pelotear.model.TokensWrapped
import ar.edu.unq.pelotear.repositories.RefreshTokenRepository
import jakarta.transaction.Transactional
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant
import java.util.*

@Service
@Transactional
open class AuthenticationService(
    private val authenticationManager: AuthenticationManager,
    private val tokenService: TokenService,
    private val jwtProperties: JwtProperties,
    private val refreshTokenRepository: RefreshTokenRepository,
    private val userDetailsService: UserDetailsService,
) {

    fun getTokens(loginRequest: LoginUserDTO): TokensWrapped {
        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(
                loginRequest.nickname,
                loginRequest.password
            )
        )
        val userDetails = userDetailsService.loadUserByUsername(loginRequest.nickname)
        val token = generateAccessToken(userDetails)
        val refreshToken = generateRefreshToken(userDetails)

        return TokensWrapped(
            accessToken = token,
            refreshToken = refreshToken
        ).also {
            refreshTokenRepository.save(
                RefreshToken(
                    token = refreshToken,
                    username = loginRequest.nickname,
                    expirationDate = Instant.now().plusMillis(jwtProperties.refreshTokenExpiration)
                )
            )
        }
    }

    fun refreshToken(token: String): TokensWrapped {
        val nickname = tokenService.extractNickname(token)
        val storedToken = refreshTokenRepository.findByToken(token)
            ?: throw InvalidRefreshTokenException()

        if (tokenService.isExpired(token) || storedToken.username != nickname)
            throw InvalidRefreshTokenException()

        val userDetails = userDetailsService.loadUserByUsername(nickname)
        val newAccessToken = generateAccessToken(userDetails)
        val newRefreshToken = generateRefreshToken(userDetails)

        refreshTokenRepository.deleteByToken(token)
        refreshTokenRepository.save(
            RefreshToken(
                token = newRefreshToken,
                username = nickname,
                expirationDate = Instant.now().plus(Duration.ofMillis(jwtProperties.refreshTokenExpiration))
            )
        )

        return TokensWrapped(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }

    private fun generateAccessToken(user: UserDetails) = generateToken(user, jwtProperties.accessTokenExpiration)
    private fun generateRefreshToken(user: UserDetails) = generateToken(user, jwtProperties.refreshTokenExpiration)

    private fun generateToken(user: UserDetails, expiration: Long): String {
        return tokenService.generate(
            nickname = user.username,
            expirationDate = Date(System.currentTimeMillis() + expiration),
        )
    }
}