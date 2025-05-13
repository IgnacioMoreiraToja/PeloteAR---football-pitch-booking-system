package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.controller.DTOs.StatsDTO
import ar.edu.unq.pelotear.model.User
import org.springframework.security.core.userdetails.UserDetails

interface UserService {
    fun createUser(user: User): User?
    fun getAllUsers(): List<User>
    fun findByID(id: String): User?
    fun deleteUser(id: String)
    fun findByNickname(nickname: String): User
    fun getUserStats(userDetails: UserDetails): StatsDTO?
}