package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.controller.DTOs.ComplexDTO
import ar.edu.unq.pelotear.controller.DTOs.ComplexResponseDTO
import ar.edu.unq.pelotear.controller.DTOs.PitchRequestDTO
import ar.edu.unq.pelotear.errores.UserNotFoundException
import ar.edu.unq.pelotear.model.Surface
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.repositories.ComplexMongoRepository
import ar.edu.unq.pelotear.repositories.ComplexPostgresRepository
import ar.edu.unq.pelotear.repositories.PitchRepository
import ar.edu.unq.pelotear.repositories.UserRepository
import org.junit.jupiter.api.*
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.web.multipart.MultipartFile
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import kotlin.test.assertTrue


@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
class ComplexServiceImplTest {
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
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var complexMongoRepository: ComplexMongoRepository

    @MockBean
    private lateinit var geocodingService: GeocodingService

    @Autowired
    private lateinit var complexPostgresRepository: ComplexPostgresRepository

    @Autowired
    private lateinit var pitchRepository: PitchRepository

    @Autowired
    private lateinit var complexService: ComplexService
    @Autowired
    private lateinit var pitchService: PitchService
    @Autowired
    private lateinit var userService: UserService
    private lateinit var complex1: ComplexDTO
    private lateinit var complex2: ComplexDTO
    private lateinit var user1: User
    private lateinit var nonPersistedUser: User
    private lateinit var file: MultipartFile
    private lateinit var userDetails1: org.springframework.security.core.userdetails.UserDetails
    private lateinit var createPitch: PitchRequestDTO
    private lateinit var createPitch2: PitchRequestDTO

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
        nonPersistedUser = User(
            nickname = "another",
            name = "John",
            lastname = "Doe",
            email = "john.doe92@example.com",
            password = "securePassword123"
        )
        file = MockMultipartFile(
            "image", // nombre del archivo
            "example.jpg", // nombre real del archivo
            "image/jpeg", // tipo de contenido (MIME type)
            "This is just a test file content".toByteArray() // contenido del archivo (en este caso, un texto convertido a bytes)
        )
        val mockedAddress = "Calle Ficticia 123, Buenos Aires"
        `when`(geocodingService.getAddressFromCoordinates(complex1.latitude, complex1.longitude))
            .thenReturn(mockedAddress)
        `when`(geocodingService.getAddressFromCoordinates(complex2.latitude, complex2.longitude))
            .thenReturn(mockedAddress)
        userService.createUser(user1)
        userDetails1 = userDetailsOf(user1)
        val complexCreado = complexService.createComplex(
            complex1,
            file,
            userDetails1)
        val complex2Creado = complexService.createComplex(
            complex2,
            file,
            userDetails1
        )
        createPitch = PitchRequestDTO(
            complexCreado.id!!,
            name = "La canchita",
            playerCapacity = 5,
            surfaceType = Surface.NATURAL_GRASS,
            isIndoor = false,
            price = 30000.00,
            extraComments = "Iluminacion led"
        )
        createPitch2 = PitchRequestDTO(
            complex2Creado.id!!,
            name = "La segunda canchita",
            playerCapacity = 11,
            surfaceType = Surface.PARQUET,
            isIndoor = true,
            price = 30000.00,
            extraComments = ""
        )
    }

    @Test
    fun `recuperar un complejo sin canchas`() {
        val complexes: List<ComplexResponseDTO> = complexService.getComplexesByOwner(userDetails1)
        assertTrue(complexes.all{ it.pitches.isEmpty() })
    }

    @Test
    fun `crear cancha para un complejo y recuperarlo con canchas`() {
        pitchService.createPitch(createPitch, file, userDetails1)
        val complexes: List<ComplexResponseDTO> = complexService.getComplexesByOwner(userDetails1)
        assertTrue(complexes.map { it.pitches }.isNotEmpty())
    }

    @Test
    fun `devolver complejos de un usuario inexistente`() {
        assertThrows<UserNotFoundException> { complexService.getComplexesByOwner(userDetailsOf(nonPersistedUser)) }
    }

    @Test
    fun `devolver complejos para un usuario que no creo ninguno`() {
        userService.createUser(nonPersistedUser)
        val complexes = complexService.getComplexesByOwner(userDetailsOf(nonPersistedUser))
        assertTrue(complexes.isEmpty())
    }
    @AfterEach
    fun `eliminar todo`() {
        pitchRepository.deleteAll()
        complexPostgresRepository.deleteAll()
        complexMongoRepository.deleteAll()
        userRepository.deleteAll()
    }

    private fun userDetailsOf(user: User): org.springframework.security.core.userdetails.UserDetails =
        UserDetails.builder()
            .username(user.nickname)
            .password(user.password)
            .authorities(emptyList())
            .build()
}