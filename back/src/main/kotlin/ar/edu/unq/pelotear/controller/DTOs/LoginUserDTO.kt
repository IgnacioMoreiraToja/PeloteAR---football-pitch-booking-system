package ar.edu.unq.pelotear.controller.DTOs

import io.swagger.v3.oas.annotations.media.Schema

data class LoginUserDTO(
    @Schema(description = "User's nickname", example = "johndoe")
    val nickname: String,
    @Schema(description = "User's password", example = "password123")
    val password: String
)
