package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<User, String> {
    fun findByEmail(email: String): User?
    fun findByNickname(nickname: String): User?
}