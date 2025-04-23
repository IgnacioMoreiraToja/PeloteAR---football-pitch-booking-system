package ar.edu.unq.pelotear.model

import com.mongodb.assertions.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import kotlin.test.Test

class ComplexTest {
    private lateinit var pitch: Pitch
    private lateinit var pitch2: Pitch
    private lateinit var complex: ComplexPostgres

    @BeforeEach
    fun init() {
        pitch = Pitch(name = "Futbol 11", price = 45000.00, playerCapacity = 11, isIndoor = true, surfaceType = Surface.NATURAL_GRASS, extraComments = "")
        pitch2 = Pitch(name = "Futbol 5", price = 25000.00, playerCapacity = 5, isIndoor = true, surfaceType = Surface.SYNTHETIC_GRASS, extraComments = "")
        complex = ComplexPostgres()
    }

    @Test
    fun testComplexConstructor() {
        val complex = ComplexPostgres()
        assertTrue(complex.name.isEmpty())  // Por valores por defecto
        assertTrue(complex.image.isEmpty())  // Por valores por defecto
        assertTrue(complex.pitches.isEmpty())  // Lista vacía por defecto
    }

    @Test
    fun agregarYQuitarCanchas() {
        complex.addPitch(pitch)
        assertEquals(1, complex.pitches.size)
        complex.addPitch(pitch2)
        assertEquals(2, complex.pitches.size)
        complex.removePitch(pitch)
        assertEquals(1, complex.pitches.size)
    }
}