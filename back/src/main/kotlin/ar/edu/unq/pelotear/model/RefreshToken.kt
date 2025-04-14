package ar.edu.unq.pelotear.model
import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "refresh_tokens")
class RefreshToken(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long?,
    @Column(name = "token")
    var token: String,

    @Column(nullable = false)
    var username: String,

    @Column(nullable = false)
    var expirationDate: Instant
) {
    constructor() : this(
        id = null,
        token = "",
        username = "",
        expirationDate = Instant.now()
    )

        constructor(token: String, username: String, expirationDate: Instant) : this(
            id = null,
            token = token,
            username = username,
            expirationDate = expirationDate
        )
    }
