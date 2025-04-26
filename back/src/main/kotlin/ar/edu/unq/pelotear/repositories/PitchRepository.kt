package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.Pitch
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface PitchRepository : JpaRepository<Pitch, Long> {
    @Query("SELECT p FROM Pitch p WHERE p.id = :pitchId AND p.complex.id = :complexId")
    fun findPitchInComplex(complexId: Long, pitchId: Long): Pitch?
}