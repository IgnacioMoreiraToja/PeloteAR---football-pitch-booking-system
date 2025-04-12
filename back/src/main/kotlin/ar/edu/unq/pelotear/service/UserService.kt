package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.model.User

interface UserService {
    fun createUser(user: User): User?
    fun getAllUsers(): List<User>
    fun findByID(id: String): User?
    fun deleteUser(id: String)
    fun findByNickname(nickname: String): User
}