package ar.edu.unq.pelotear.ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.configuration.JwtProperties
import ar.edu.unq.pelotear.ar.edu.unq.pelotear.controller.DTOs.LoginUserDTO
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.stereotype.Service
import java.util.*

@Service
class AuthenticationService(
    private val authenticationManager: AuthenticationManager,
    private val tokenService: TokenService,
    private val jwtProperties: JwtProperties,
) {

    fun getToken(loginRequest: LoginUserDTO): String {
        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(
                loginRequest.nickname,
                loginRequest.password
            )
        )

        val token = tokenService.generate(
            nickname = loginRequest.nickname,
            expirationDate = Date(System.currentTimeMillis() + jwtProperties.accessTokenExpiration),
        )

        return token
    }
}