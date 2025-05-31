package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.implementations.EmailSenderServiceImpl
import ar.edu.unq.pelotear.utils.getHTML
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
class EmailSenderServiceImplTest {
    companion object {
        @Container
        val mongoDBContainer = MongoDBContainer("mongo:6.0")

        @Container
        val postgresContainer = PostgreSQLContainer("postgres:15.3").apply {
            withDatabaseName("testdb")
            withUsername("test")
            withPassword("test")
        }

        @JvmStatic
        @DynamicPropertySource
        fun mongoProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl)
        }

        @BeforeAll
        @JvmStatic
        fun printPostgresConnectionInfo() {
            println("JDBC URL: ${postgresContainer.jdbcUrl}")
            println("Username: ${postgresContainer.username}")
            println("Password: ${postgresContainer.password}")
        }
    }
    @Autowired
    lateinit var emailSenderServiceImpl: EmailSenderServiceImpl

    @Test
    fun sendEmail() {
        var html: String = getHTML("2024-04-20", "16:00","El usuario Rodriguito reservo en la cancha El sapo pepe a las 16:00hs")
        emailSenderServiceImpl.sendEmail("Cancha alquilada", html, "cristopherbechtholdt@gmail.com")
        assertTrue(true)
    }
}