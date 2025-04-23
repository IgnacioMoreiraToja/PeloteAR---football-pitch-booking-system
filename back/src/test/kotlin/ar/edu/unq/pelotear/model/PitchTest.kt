import ar.edu.unq.pelotear.model.Pitch
import ar.edu.unq.pelotear.model.Surface
import com.mongodb.assertions.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertFalse


class PitchTest {

    @Test
    fun testPitchCreationWithDefaultValues() {
        val pitch = Pitch()

        // Verificar valores por defecto
        assertEquals("", pitch.name)
        assertEquals(0.0, pitch.price)
        assertEquals(0, pitch.playerCapacity)
        assertFalse(pitch.isIndoor)
        assertEquals(Surface.OTHER, pitch.surfaceType)
        assertEquals("", pitch.extraComments)
    }

    @Test
    fun testPitchCreationWithCustomValues() {
        val pitch = Pitch(
            name = "Pitch 1",
            price = 100.0,
            playerCapacity = 5,
            isIndoor = true,
            surfaceType = Surface.SYNTHETIC_GRASS,
            extraComments = "Césped sintético"
        )

        assertEquals("Pitch 1", pitch.name)
        assertEquals(100.0, pitch.price)
        assertEquals(5, pitch.playerCapacity)
        assertTrue(pitch.isIndoor)
        assertEquals(Surface.SYNTHETIC_GRASS, pitch.surfaceType)
        assertEquals("Césped sintético", pitch.extraComments)
    }

    @Test
    fun validationsInvalidPitchs() {
        // pitch with negative price
        assertThrows<Exception>{ Pitch(price= -100.00) }
        // pitch with invalid ammount of players, less than 3
        assertThrows<Exception>{ Pitch(playerCapacity = 2)}
        // pitch with invalid ammount of players, more than 11
        assertThrows<Exception>{ Pitch(playerCapacity = 12)}
    }
}