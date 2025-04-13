package ar.edu.unq.pelotear.controller

import ar.edu.unq.pelotear.controller.DTOs.CreateUserDTO
import ar.edu.unq.pelotear.controller.DTOs.LoginUserDTO
import ar.edu.unq.pelotear.controller.DTOs.UserDTO
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.service.AuthenticationService
import ar.edu.unq.pelotear.service.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.headers.Header
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/users")
class UserController(
    private val userService: UserService,
    private val authenticationService: AuthenticationService
) {

    @Operation(
        summary = "Create a new user",
        description = "Creates a new user with the provided details. Returns the created user and the JWT access and refresh token.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "User created successfully",
                headers = [
                    Header(name = "Authorization", description = "Bearer token for authentication"),
                    Header(name = "Refresh-Token", description = "Token used to refresh access token")
                ],
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = UserDTO::class)
                )]
            ),
            ApiResponse(
                responseCode = "400",
                description = "Bad request",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = String::class)
                )]
            ),
            ApiResponse(
                responseCode = "409",
                description = "Conflict",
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
    @PostMapping("/register")
    fun createUser(@Valid @RequestBody user: CreateUserDTO): ResponseEntity<UserDTO> {
        val savedUser = userService.createUser(user.toModel())
            ?: return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()

        val loginDTO = LoginUserDTO(
            nickname = savedUser.nickname,
            password = user.password
        )

        val tokens = authenticationService.getTokens(loginDTO)
        val headers = HttpHeaders()
        headers["Authorization"] = tokens.accessToken
        headers["Refresh-Token"] = tokens.refreshToken
        return ResponseEntity
            .ok()
            .headers(headers)
            .body(savedUser.toDTO())
    }

    @GetMapping
    fun getAllUsers(): List<UserDTO> {
        return userService.getAllUsers()
            .map { it.toDTO() }
    }

    @GetMapping("/id")
    fun getUserById(@PathVariable id: String): UserDTO? {
        return userService.findByID(id)
            ?.toDTO()
    }

    @DeleteMapping("/{id}")
    fun deleteUser(@PathVariable id: String) {
        return userService.deleteUser(id)
    }

    private fun CreateUserDTO.toModel(): User {
        return User(
            nickname = this.nickname,
            name = this.name,
            lastname = this.lastname,
            email = this.email,
            password = this.password
        )
    }

    private fun User.toDTO(): UserDTO {
        return UserDTO(
            id = this.id,
            name = this.name,
            email = this.email
        )
    }
}