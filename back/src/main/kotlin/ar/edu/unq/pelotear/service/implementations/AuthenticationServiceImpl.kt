package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores.NicknameAlreadyExistsException
import ar.edu.unq.pelotear.configuration.JwtProperties
import ar.edu.unq.pelotear.controller.DTOs.CreateUserDTO
import ar.edu.unq.pelotear.controller.DTOs.LoginUserDTO
import ar.edu.unq.pelotear.errores.InvalidRefreshTokenException
import ar.edu.unq.pelotear.model.RefreshToken
import ar.edu.unq.pelotear.model.TokensWrapped
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.service.AuthenticationService
import ar.edu.unq.pelotear.service.UserService
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.Instant
import java.util.*

@Service
@Transactional
open class AuthenticationServiceImpl(
    private val authenticationManager: AuthenticationManager,
    private val tokenService: TokenServiceImpl,
    private val jwtProperties: JwtProperties,
    private val userDetailsService: UserDetailsService,
    private val refreshTokenService: RefreshTokenServiceImpl,
    private val userService: UserService,
): AuthenticationService {

    override fun getTokens(loginRequest: LoginUserDTO): TokensWrapped {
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
            refreshTokenService.save(
                RefreshToken(
                    token = refreshToken,
                    username = loginRequest.nickname,
                    expirationDate = Instant.now().plusMillis(jwtProperties.refreshTokenExpiration)
                )
            )
        }
    }

    override fun refreshToken(token: String): TokensWrapped {
        val nickname = tokenService.extractNickname(token)
        val storedToken = refreshTokenService.findByToken(token)
            ?: throw InvalidRefreshTokenException()

        if (tokenService.isExpired(token) || storedToken.username != nickname)
            throw InvalidRefreshTokenException()

        val userDetails = userDetailsService.loadUserByUsername(nickname)
        val newAccessToken = generateAccessToken(userDetails)
        val newRefreshToken = generateRefreshToken(userDetails)

        refreshTokenService.saveAndUpdate(
            token,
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

    override fun registerUser(user: User): Pair<User, TokensWrapped> {
        val savedUser = userService.createUser(user)
            ?: throw NicknameAlreadyExistsException()

        val loginDTO = LoginUserDTO(
            nickname = savedUser.nickname,
            password = savedUser.password
        )

        val tokens = this.getTokens(loginDTO)

        return Pair(savedUser, tokens)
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