package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores.UserNotFoundException
import ar.edu.unq.pelotear.repositories.UserRepository
import ar.edu.unq.pelotear.model.User
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository,
    private val encoder: PasswordEncoder
) {

    fun createUser(user: User): User? {
        val existingUser = userRepository.findByNickname(user.nickname)
        if (existingUser != null) {
            return null // User with the same nickname already exists
        }
        user.encodePassword(encoder)
        userRepository.save(user)
        return user
    }

    fun getAllUsers(): List<User> {
        return userRepository.findAll()
    }

    fun findByID(id: String): User? {
        return  userRepository.findById(id).orElse(null)
    }

    fun deleteUser(id: String) {
        return userRepository.deleteById(id)
    }

    fun findByNickname(nickname: String): User {
        return userRepository.findByNickname(nickname)
            ?: throw UserNotFoundException()
    }
}