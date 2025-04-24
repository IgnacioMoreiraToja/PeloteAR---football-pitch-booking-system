package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.ComplexPostgres
import ar.edu.unq.pelotear.model.User
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ComplexPostgresRepository : JpaRepository<ComplexPostgres, Long> {
    fun getAllByOwnerIs(owner: User): List<ComplexPostgres>
}
