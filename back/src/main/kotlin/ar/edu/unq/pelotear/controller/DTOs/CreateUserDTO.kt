package ar.edu.unq.pelotear.controller.DTOs

data class CreateUserDTO(
    val nickname: String,
    val name: String,
    val lastname: String,
    val email: String,
    val password: String
)
