package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.Pitch
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface PitchRepository : JpaRepository<Pitch, Long> {


    fun findByIdAndComplexId(pitchId: Long, seatId: Long): Optional<Pitch>

    @Modifying
    @Query("DELETE FROM Pitch p WHERE p.id = :pitchId AND p.complex.id = :complexId")
    fun deleteByIdAndComplexId(pitchId: Long, complexId: Long)

}