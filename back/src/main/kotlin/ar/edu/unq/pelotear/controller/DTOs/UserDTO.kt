package ar.edu.unq.pelotear.controller.DTOs

import ar.edu.unq.pelotear.model.User

data class UserDTO(
    val id: Long?,
    val name: String,
    val email: String
) {
    companion object {
        fun fromModel(user: User): UserDTO {
            return UserDTO(
                id = user.id,
                name = user.name,
                email = user.email
            )
        }
    }
}
