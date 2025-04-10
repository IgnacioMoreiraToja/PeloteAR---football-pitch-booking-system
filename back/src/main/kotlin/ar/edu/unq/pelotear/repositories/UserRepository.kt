package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface UserRepository : JpaRepository<User, String> {
    fun findByEmail(email: String): User?
}