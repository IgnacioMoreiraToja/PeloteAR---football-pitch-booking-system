package ar.edu.unq.pelotear.controller

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.controller.DTOs.LoginUserDTO
import ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.AuthenticationService
import ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.TokenService
import ar.edu.unq.pelotear.controller.DTOs.CreateUserDTO
import ar.edu.unq.pelotear.controller.DTOs.UserDTO
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.service.UserService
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

    @PostMapping("/register")
    fun createUser(@RequestBody user: CreateUserDTO): ResponseEntity<UserDTO> {
        val savedUser = userService.createUser(user.toModel())
            ?: return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()

        val loginDTO = LoginUserDTO(
            nickname = savedUser.nickname,
            password = user.password
        )

        val token = authenticationService.getToken(loginDTO)
        val headers = HttpHeaders()
        headers["Authorization"] = token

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