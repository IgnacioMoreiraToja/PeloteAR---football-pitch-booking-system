package ar.edu.unq.pelotear.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import kotlin.test.Test

class UserTest {
    private lateinit var userPepon: User

    @BeforeEach
    fun setUp() {
        userPepon = User(
            id = 20310,
            nickname = "test",
            name = "pepon",
            lastname = "test2",
            email = "pepon@gmail.com",
            password = "test"
        )
    }

    @Test
    fun testUserName() {
        assertEquals("pepon", userPepon.name)
    }

    @Test
    fun testEmail() {
        assertEquals("pepon@gmail.com", userPepon.email)
    }

    @Test
    fun testID() {
        assertEquals(20310, userPepon.id)
    }

    @Test
    fun testPassword() {
        assertEquals("test", userPepon.password)
    }
}