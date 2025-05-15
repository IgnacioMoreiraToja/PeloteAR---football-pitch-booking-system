package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.controller.DTOs.*
import ar.edu.unq.pelotear.model.Surface
import ar.edu.unq.pelotear.model.User
import ar.edu.unq.pelotear.repositories.*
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
import java.util.Date
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class UserServiceImplTest {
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
    private lateinit var matchService: MatchService

    @Autowired
    private lateinit var reservationService: ReservationService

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
    private lateinit var reservationRepository: ReservationRepository

    @Autowired
    private lateinit var matchRepository: MatchRepository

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
            userDetails1
        )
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
            complexCreado.id!!,
            name = "La segunda canchita",
            playerCapacity = 11,
            surfaceType = Surface.PARQUET,
            isIndoor = true,
            price = 30000.00,
            extraComments = ""
        )
        createPitch3 = PitchRequestDTO(
            complex2Creado.id!!,
            name = "La tercera canchita",
            playerCapacity = 7,
            surfaceType = Surface.NATURAL_GRASS,
            isIndoor = false,
            price = 30000.00,
            extraComments = ""
        )
    }

    @Test
    fun `cargar un partido a un usuario y buscar estadisticas`() {
        val pitch = pitchService.createPitch(createPitch, file, userDetails1)
        val reservationRequest = ReservationRequestDTO(
            date = Date(),
            hour = "16:00",
            seatID = createPitch.complexID,
            fieldID = pitch.id!!,
        )
        val reservation = reservationService.createReservation(reservationRequest, userDetails2)
        val matchRequest = MatchRequestDTO(
            turnId = reservation.id,
            goals = 8,
            assists = 2,
            localTeamGoals = 10,
            visitorTeamGoals = 11
        )
        matchService.createMatch(matchRequest, userDetails2)

        val statsDTO = userService.getUserStats(userDetails2)
        assertEquals(8, statsDTO.goals)
        assertEquals(2, statsDTO.assists)
        assertEquals(0, statsDTO.matchesWon)
        assertEquals(1, statsDTO.matchesLost)
        assertEquals(pitch.complex?.name, statsDTO.favoriteComplexName)
    }

    @Test
    fun `cargar 3 partidos a un usuario y buscas estadisticas`() {
        val pitch = pitchService.createPitch(createPitch, file, userDetails1)
        val pitch2 = pitchService.createPitch(createPitch2, file, userDetails1)
        val pitch3 = pitchService.createPitch(createPitch3, file, userDetails1)
        val reservationRequest = ReservationRequestDTO(
            date = Date(),
            hour = "16:00",
            seatID = createPitch.complexID,
            fieldID = pitch.id!!,
        )
        val reservationRequest2 = ReservationRequestDTO(
            date = Date(),
            hour = "19:00",
            seatID = createPitch2.complexID,
            fieldID = pitch2.id!!,
        )
        val reservationRequest3 = ReservationRequestDTO(
            date = Date(),
            hour = "20:00",
            seatID = createPitch3.complexID,
            fieldID = pitch3.id!!,
        )
        val reservation1 = reservationService.createReservation(reservationRequest, userDetails2)
        val reservation2 = reservationService.createReservation(reservationRequest2, userDetails2)
        val reservation3 = reservationService.createReservation(reservationRequest3, userDetails2)
        val matchRequest1 = MatchRequestDTO(
            turnId = reservation1.id,
            goals = 8,
            assists = 2,
            localTeamGoals = 15,
            visitorTeamGoals = 11
        )
        val matchRequest2 = MatchRequestDTO(
            turnId = reservation2.id,
            goals = 8,
            assists = 2,
            localTeamGoals = 10,
            visitorTeamGoals = 11
        )
        val matchRequest3 = MatchRequestDTO(
            turnId = reservation3.id,
            goals = 8,
            assists = 2,
            localTeamGoals = 10,
            visitorTeamGoals = 11
        )

        matchService.createMatch(matchRequest1, userDetails2)
        matchService.createMatch(matchRequest2, userDetails2)
        matchService.createMatch(matchRequest3, userDetails2)

        val statsDTO = userService.getUserStats(userDetails2)
        assertEquals(24, statsDTO.goals)
        assertEquals(6, statsDTO.assists)
        assertEquals(3, statsDTO.matchesPlayed)
        assertEquals(1, statsDTO.matchesWon)
        assertEquals(2, statsDTO.matchesLost)
        assertEquals(pitch.complex?.name, statsDTO.favoriteComplexName)
        assertEquals(pitch2.complex?.name, statsDTO.favoriteComplexName)
        assertTrue(statsDTO.favoriteComplexName != pitch3.complex?.name)

    }

    @AfterEach
    fun `delete All`() {
        matchRepository.deleteAll()
        reservationRepository.deleteAll()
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