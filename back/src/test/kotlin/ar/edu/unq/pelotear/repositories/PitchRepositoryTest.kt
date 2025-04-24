package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.Pitch
import ar.edu.unq.pelotear.model.Surface
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.test.context.ActiveProfiles
import org.testcontainers.junit.jupiter.Testcontainers

@DataJpaTest
@ActiveProfiles("test")
open class PitchRepositoryTest {

    @Autowired
    lateinit var pitchRepository: PitchRepository

    @Test
    fun `Save and recover a pitch`() {
        val pitch = Pitch(name = "Cancha 1", playerCapacity = 5, image = "image.png", surfaceType = Surface.OTHER, isIndoor = false, price = 100.0, extraComments = "Iluminacion LED")
        val saved = pitchRepository.save(pitch)

        val encontrado = pitchRepository.findById(saved.id!!)

        assertEquals(true, encontrado.isPresent)
        assertEquals(pitch.name, encontrado.get().name)
        assertEquals(pitch.playerCapacity, encontrado.get().playerCapacity)
    }

    @Test
    fun `Delete a pitch`() {
        val pitch = Pitch(name = "Cancha 1", playerCapacity = 5, image = "image.png", surfaceType = Surface.OTHER, isIndoor = false, price = 100.0, extraComments = "Iluminacion LED")
        val saved = pitchRepository.save(pitch)

        pitchRepository.delete(saved)

        val encontrado = pitchRepository.findById(saved.id!!)

        assertEquals(false, encontrado.isPresent)
    }

    @Test
    fun `get all pitches`() {
        val pitch1 = Pitch(name = "Cancha 1", playerCapacity = 5, image = "image.png", surfaceType = Surface.OTHER, isIndoor = false, price = 100.0, extraComments = "Iluminacion LED")
        val pitch2 = Pitch(name = "Cancha 2", playerCapacity = 6, image = "image2.png", surfaceType = Surface.OTHER, isIndoor = true, price = 200.0, extraComments = "Iluminacion LED")
        pitchRepository.save(pitch1)
        pitchRepository.save(pitch2)

        val pitches = pitchRepository.findAll()

        assertEquals(2, pitches.size)
    }

    @AfterEach
    fun `delete all pitches`() {
        pitchRepository.deleteAll()
    }
}
