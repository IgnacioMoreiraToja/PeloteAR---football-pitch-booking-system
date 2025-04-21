package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.ComplexPostgres
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ComplexPostgresRepository : JpaRepository<ComplexPostgres, Long> {}
