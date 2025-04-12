package ar.edu.unq.pelotear.model
import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "refresh_tokens")
class RefreshToken(
    @Id
    val token: String,

    @Column(nullable = false)
    val username: String,

    @Column(nullable = false)
    val expirationDate: Instant
) {
    constructor() : this(
        token = "",
        username = "",
        expirationDate = Instant.now()
    )
}
