package ar.edu.unq.pelotear.controller.DTOs

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateUserDTO(
    @Schema(
        description = "Nickname of the user, min 3 chars max 20 chars",
        example = "nickname123"
    )
    @Size(min = 3, max = 20)
    @field:Size(min = 3, max = 20)
    @field:NotBlank(message = "Nickname cannot be empty")
    val nickname: String,
    @Schema(
        description = "Name of the user, min 3 chars max 20 chars",
        example = "John"
    )
    @field:Size(min = 3, max = 20)
    @field:NotBlank(message = "Name cannot be empty")
    val name: String,
    @Schema(
        description = "Last name of the user, min 3 chars max 20 chars",
        example = "Doe"
    )
    @Size(min = 3, max = 20)
    val lastname: String,
    @Schema(
        description = "Email of the user, must be a valid email address",
    )
    @field:NotBlank(message = "Email cannot be empty")
    @field:Email(message = "Email should be valid")
    val email: String,
    @Schema(
        description = "Password of the user, min 6 chars and a number",
        example = "password123"
    )
    @field:NotBlank(message = "Password cannot be empty")
    @field:Size(min = 6, message = "Password must be at least 6 characters long")
    val password: String
)
