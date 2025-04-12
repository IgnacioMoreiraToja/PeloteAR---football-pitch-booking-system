package ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.errores.UserNotFoundException
import ar.edu.unq.pelotear.repositories.UserRepository
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.service.UserService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class UserServiceImpl(
    private val userRepository: UserRepository,
    private val encoder: PasswordEncoder
): UserService {

    override fun createUser(user: User): User? {
        val existingUser = userRepository.findByNickname(user.nickname)
        if (existingUser != null) {
            return null // User with the same nickname already exists
        }
        user.encodePassword(encoder)
        userRepository.save(user)
        return user
    }

    override fun getAllUsers(): List<User> {
        return userRepository.findAll()
    }

    override fun findByID(id: String): User? {
        return  userRepository.findById(id).orElse(null)
    }

    override fun deleteUser(id: String) {
        return userRepository.deleteById(id)
    }

    override fun findByNickname(nickname: String): User {
        return userRepository.findByNickname(nickname)
            ?: throw UserNotFoundException()
    }
}