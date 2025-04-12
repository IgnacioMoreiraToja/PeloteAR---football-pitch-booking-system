package ar.edu.unq.pelotear.controller

import ar.edu.unq.pelotear.controller.DTOs.LoginUserDTO
import ar.edu.unq.pelotear.controller.DTOs.RefreshTokenDTO
import ar.edu.unq.pelotear.controller.DTOs.UserDTO
import ar.edu.unq.pelotear.model.TokensWrapped
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.service.AuthenticationService
import ar.edu.unq.pelotear.service.TokenService
import ar.edu.unq.pelotear.service.UserService
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authenticationService: AuthenticationService,
    private val userService: UserService,
    private val tokenService: TokenService
) {

    @PostMapping("/login")
    fun login(@RequestBody loginRequest: LoginUserDTO): ResponseEntity<UserDTO> {
        val tokens: TokensWrapped = authenticationService.getTokens(loginRequest)

        val userDTO = userService.findByNickname(loginRequest.nickname).toDTO()
        val headers = HttpHeaders()
        headers["Authorization"] = tokens.accessToken
        headers["Refresh-Token"] = tokens.refreshToken
        return ResponseEntity.ok()
            .headers(headers)
            .body(userDTO)
    }

    @PostMapping("/refresh")
    fun refresh(
        @RequestBody refreshRequest: RefreshTokenDTO
    ): ResponseEntity<UserDTO> {
        val tokens: TokensWrapped = authenticationService.refreshToken(refreshRequest.token)
        val headers = HttpHeaders()
        headers["Authorization"] = tokens.accessToken
        headers["Refresh-Token"] = tokens.refreshToken
        val user: User = userService.findByNickname(tokenService.extractNickname(tokens.accessToken))
        return ResponseEntity.ok()
            .headers(headers)
            .body(user.toDTO())
    }

    private fun User.toDTO(): UserDTO {
        return UserDTO(
            id = this.id,
            name = this.name,
            email = this.email
        )
    }
}