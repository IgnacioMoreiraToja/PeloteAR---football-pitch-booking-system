package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores.NicknameAlreadyExistsException
import ar.edu.unq.pelotear.controller.DTOs.StatsDTO
import ar.edu.unq.pelotear.errores.UserNotFoundException
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.repositories.MatchRepository
import ar.edu.unq.pelotear.repositories.UserRepository
import ar.edu.unq.pelotear.service.UserService
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
open class UserServiceImpl(
    private val userRepository: UserRepository,
    private val encoder: PasswordEncoder,
    private val matchRepository: MatchRepository
): UserService {

    override fun createUser(user: User): User {
        val existingUser = userRepository.findByNickname(user.nickname)
        if (existingUser != null) {
            throw NicknameAlreadyExistsException()
        }
        user.encodePassword(encoder)
        userRepository.save(user)
        return user
    }

    override fun getAllUsers(): List<User> {
        return userRepository.findAll()
    }

    override fun findByID(id: String): User? {
        return userRepository.findById(id)
            .orElseThrow { UserNotFoundException() }
    }

    override fun getUserStats(userDetails: UserDetails): StatsDTO {
        val user = userRepository.findByNickname(userDetails.username)
    val stats = matchRepository.getStatsByUserId(user?.id!!) ?: throw UserNotFoundException()
       val complexName = matchRepository.getFavoriteComplexNameByUserId(user.id)
        return StatsDTO(
            userId = stats.userId ,
            goals = stats.goals?: 0,
            assists = stats.assists?: 0,
            matchesPlayed = stats.matchesPlayed?: 0,
            matchesWon = stats.matchesWon ?: 0,
            matchesLost = stats.matchesLost ?: 0,
            favoriteComplexName = complexName ?: "Sede no disponible",)
    }

    override fun deleteUser(id: String) {
        return userRepository.deleteById(id)
    }

    override fun findByNickname(nickname: String): User {
        return userRepository.findByNickname(nickname)
            ?: throw UserNotFoundException()
    }
}