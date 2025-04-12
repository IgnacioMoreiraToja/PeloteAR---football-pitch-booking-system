package ar.edu.unq.pelotear.controller

import ar.edu.unq.pelotear.controller.DTOs.LoginUserDTO
import ar.edu.unq.pelotear.controller.DTOs.RefreshTokenDTO
import ar.edu.unq.pelotear.controller.DTOs.UserDTO
import ar.edu.unq.pelotear.model.TokensWrapped
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.service.AuthenticationService
import ar.edu.unq.pelotear.service.TokenService
import ar.edu.unq.pelotear.service.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.headers.Header
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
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

    @Operation(
        summary = "Login from user",
        description = """Log ins the user and returns a JWT token. The token is used to authenticate the user in subsequent requests.
                The token is valid for 1 hour.
                The refresh token is used to obtain a new access token when the current one expires. It is valid for 1 day""",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "User logged in successfully",
                headers = [
                    Header(name = "Authorization", description = "Bearer token for authentication"),
                    Header(name = "Refresh-Token", description = "Token used to refresh access token")
                ],
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = UserDTO::class)
                )]
            ), ApiResponse(
                responseCode = "400",
                description = "UserNotFoundException",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = String::class)
                )]
            ), ApiResponse(
                responseCode = "500",
                description = "Internal server error",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = String::class)
                )]
            )
        ]

    )
    @PostMapping("/login")
    fun login(@Valid @RequestBody loginRequest: LoginUserDTO): ResponseEntity<UserDTO> {
        val tokens: TokensWrapped = authenticationService.getTokens(loginRequest)

        val userDTO = userService.findByNickname(loginRequest.nickname).toDTO()
        val headers = HttpHeaders()
        headers["Authorization"] = tokens.accessToken
        headers["Refresh-Token"] = tokens.refreshToken
        return ResponseEntity.ok()
            .headers(headers)
            .body(userDTO)
    }

    @Operation(
        summary = "Refresh JWT token",
        description = """
        Receives a valid refresh token and returns a new JWT access token in the response headers.
        The new access token is valid for 1 hour.
        The refresh token is also renewed and valid for 1 day.
    """,
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Tokens refreshed successfully. New tokens are returned in response headers.",
                headers = [
                    Header(name = "Authorization", description = "New JWT access token"),
                    Header(name = "Refresh-Token", description = "New refresh token")
                ],
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = UserDTO::class)
                )]
            ),
            ApiResponse(
                responseCode = "401",
                description = "Invalid or expired refresh token",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = String::class)
                )]
            ),
            ApiResponse(
                responseCode = "500",
                description = "Internal server error",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = String::class)
                )]
            )
        ]
    )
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