package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.controller.DTOs.ComplexDTO
import ar.edu.unq.pelotear.model.User
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

typealias UserDetails = org.springframework.security.core.userdetails.User
@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
open class PitchServiceImplTest {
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
    }

    @Autowired
    private lateinit var complexService: ComplexService
    @Autowired
    private lateinit var pitchService: PitchService

    @Autowired
    private lateinit var userService: UserService
    private lateinit var complex1: ComplexDTO
    private lateinit var complex2: ComplexDTO
    private lateinit var user1: User

    @BeforeEach
    fun `set up`() {
        complex1 = ComplexDTO(
            name = "Club Deportivo El Bosque",
            latitude = -34.603722,
            longitude = -58.381592,
            telephone = "+54 11 1234-5678",
            openingHours = "08:00",
            closingHours = "22:00"
        )
        complex2 = ComplexDTO(
            name = "Complejo La Canchita",
            latitude = -34.615803,
            longitude = -58.433298,
            telephone = "+54 11 8765-4321",
            openingHours = "09:00",
            closingHours = "23:00"
        )
        user1 = User(
            nickname = "john_doe92",
            name = "John",
            lastname = "Doe",
            email = "john.doe92@example.com",
            password = "securePassword123"
        )
        val file = MockMultipartFile(
            "image", // nombre del archivo
            "example.jpg", // nombre real del archivo
            "image/jpeg", // tipo de contenido (MIME type)
            "This is just a test file content".toByteArray() // contenido del archivo (en este caso, un texto convertido a bytes)
        )
        userService.createUser(user1)
        complexService.createComplex(
            complex1,
            file,
            UserDetails.builder()
                .username(user1.nickname)
                .password(user1.password)
                .build())
    }
}