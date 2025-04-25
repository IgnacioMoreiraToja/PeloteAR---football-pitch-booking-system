package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.ComplexPostgres
import ar.edu.unq.pelotear.model.User
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface ComplexPostgresRepository : JpaRepository<ComplexPostgres, Long> {
    fun findByIdAndOwnerId(id: Long, ownerId: Long): Optional<ComplexPostgres>
    fun getAllByOwnerIs(owner: User): List<ComplexPostgres>
}
