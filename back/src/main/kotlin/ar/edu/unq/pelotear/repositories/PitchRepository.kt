package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.Pitch
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PitchRepository : JpaRepository<Pitch, Long> {
}