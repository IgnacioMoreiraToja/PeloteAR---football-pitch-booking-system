package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.controller.DTOs.UpdatePitchDTO
import ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores.ComplexNotFoundException
import ar.edu.unq.pelotear.controller.DTOs.ComplexDTO
import ar.edu.unq.pelotear.controller.DTOs.ComplexResponseDTO
import ar.edu.unq.pelotear.controller.DTOs.PitchRequestDTO
import ar.edu.unq.pelotear.errores.PitchNotFoundException
import ar.edu.unq.pelotear.errores.UserNotFoundException
import ar.edu.unq.pelotear.model.Surface
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.repositories.ComplexMongoRepository
import ar.edu.unq.pelotear.repositories.ComplexPostgresRepository
import ar.edu.unq.pelotear.repositories.PitchRepository
import ar.edu.unq.pelotear.repositories.UserRepository
import com.mongodb.assertions.Assertions.assertFalse
import org.junit.jupiter.api.*
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.web.multipart.MultipartFile
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import kotlin.test.assertEquals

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
    private lateinit var user2: User
    private lateinit var nonPersistedUser: User
    private lateinit var file: MultipartFile
    private lateinit var userDetails1: org.springframework.security.core.userdetails.UserDetails
    private lateinit var userDetails2: org.springframework.security.core.userdetails.UserDetails
    private lateinit var createPitch: PitchRequestDTO
    private lateinit var createPitch2: PitchRequestDTO
    private lateinit var createPitch3: PitchRequestDTO
    private lateinit var updatePitch: UpdatePitchDTO
    private lateinit var complexCreado: ComplexResponseDTO
    private lateinit var complex2Creado: ComplexResponseDTO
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
        user2 = User(
            nickname = "jack992",
            name = "Jack",
            lastname = "Fries",
            email = "jack.fries992@example.com",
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
        userService.createUser(user2)
        userDetails2 = userDetailsOf(user2)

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
         createPitch3 = PitchRequestDTO(
             123123123L,
             name = "La segunda canchita",
             playerCapacity = 11,
             surfaceType = Surface.PARQUET,
             isIndoor = true,
             price = 30000.00,
             extraComments = ""
         )
        updatePitch = UpdatePitchDTO(name = "El nuevo nombre",
            playerCapacity = 11,
            surfaceType = Surface.PARQUET,
            isIndoor = true,
            price = 30.00,
            extraComments = "Nuevos datos")
    }

    @Test
    fun `crear cancha para un usuario y una sede`() {
        val pitch = pitchService.createPitch(createPitch, file, userDetails1)
        val pitchRecuperada = pitchService.findByIdAndComplexId(pitch.id!!, pitch.complex?.id!!)
        assertEquals(30000.00, pitchRecuperada.price)
        assertEquals("La canchita", pitchRecuperada.name)
        assertFalse(pitchRecuperada.isIndoor)
    }

    @Test
    fun `crear cancha de un usuario inexistente`() {
        assertThrows<UserNotFoundException> { pitchService.createPitch(createPitch, file, userDetailsOf(nonPersistedUser)) }
    }

    @Test
    fun `crear cancha de una sede inexistente`() {
        assertThrows<ComplexNotFoundException> { pitchService.createPitch(createPitch3, file, userDetails1)  }
    }

    @Test
    fun `crear cancha con nombre repetido`() {
        pitchService.createPitch(createPitch, file, userDetails1)
        assertThrows<DataIntegrityViolationException> { pitchService.createPitch(createPitch, file, userDetails1) } }
    @Test
    fun `crear cancha y modificarla cambia sus datos`() {
        val pitch = pitchService.createPitch(createPitch, file, userDetails1)

        val updatedPitch = pitchService.updatePitch(pitch.complex?.id!!, pitch.id!!, updatePitch, null, userDetails1)
        assertEquals("El nuevo nombre", updatedPitch.name)
        assertEquals(11, updatedPitch.playerCapacity)
        assertEquals(Surface.PARQUET, updatedPitch.surfaceType)
        assertEquals(true, updatedPitch.isIndoor)
        assertEquals(30.00, updatedPitch.price)
        assertEquals("Nuevos datos", updatedPitch.extraComments)
    }

    @Test
    fun `modificar cancha con complejo invalido`() {
        assertThrows<ComplexNotFoundException> {
            pitchService.updatePitch(
                12321032193L,
                12312L, updatePitch,
                null,
                userDetails1)
        }
    }

    @Test
    fun `modificar cancha con usuario invalido`() {
        assertThrows<UserNotFoundException> {
            pitchService.updatePitch(
                createPitch3.complexID,
                12312L,
                updatePitch,
                null,
                userDetailsOf(nonPersistedUser))  }
    }

    @Test
    fun `modificar cancha invalida`() {
        assertThrows<PitchNotFoundException> {
            pitchService.updatePitch(
                createPitch2.complexID,
                12312L,
                updatePitch,
                null,
                userDetails1)  }
    }

    @Test
    fun `eliminar cancha satisfactoriamente`() {
        val pitch = pitchService.createPitch(createPitch, file, userDetails1)
        pitchService.deletePitchBySeatAndId(pitch.complex?.id!!, pitch.id!!, userDetails1)
        assertThrows<PitchNotFoundException> { pitchService.findByIdAndComplexId(pitch.id!!, pitch.complex?.id!!) }
    }

    @Test
    fun `eliminar cancha de usuario no dueño tira error`() {
        val pitch = pitchService.createPitch(createPitch, file, userDetails1)
        assertThrows<ComplexNotFoundException>{pitchService.deletePitchBySeatAndId(pitch.complex?.id!!, pitch.id!!, userDetails2)}


    }

    @Test
    fun `generar stats satisfactoriamente`() {
        val stats = userService.getUserStats(userDetails1)
        assertEquals(0, stats?.goals)
        println(stats)
    }

    @AfterEach
    fun `delete All`() {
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