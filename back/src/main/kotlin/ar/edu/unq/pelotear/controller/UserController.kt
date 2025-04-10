package ar.edu.unq.pelotear.controller

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.controller.DTOs.CreateUserDTO
import ar.edu.unq.pelotear.ar.edu.unq.pelotear.controller.DTOs.UserDTO
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.service.UserService
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.*

@RestController
@RequestMapping("/users")
class UserController(
    private val userService: UserService
) {

    @PostMapping
    fun createUser(@RequestBody user: CreateUserDTO): UserDTO? {
        return userService.createUser(user.toModel())
            ?.toDTO()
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
    fun deleteUser(@PathVariable id: String): Unit {
        return userService.deleteUser(id)
    }

    private fun CreateUserDTO.toModel(): User {
        return User(
            id = UUID.randomUUID().toString(),
            name = this.name,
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