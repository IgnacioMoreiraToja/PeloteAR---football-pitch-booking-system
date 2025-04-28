package ar.edu.unq.pelotear.model

import jakarta.persistence.*

@Entity
@Table(name = "pitch",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["complex_id", "name"])
    ])
class Pitch(

    @Id
    @GeneratedValue
    val id: Long? = null,

    var name: String = "",

    @Lob
    @Column(columnDefinition = "TEXT", nullable = false)
    var image: String = "",

    var playerCapacity: Int = 5,

    @Enumerated(EnumType.STRING)
    var surfaceType: Surface = Surface.OTHER,

    var isIndoor: Boolean = false,

    var price: Double = 0.0,

    var extraComments: String = "",

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complex_id", nullable = false)
    var complex: ComplexPostgres? = null
) {
    init {
        require(price >= 0) { "Price must be non-negative" }
        require(playerCapacity in 5..11) { "Player capacity must be between 5 and 11" }
    }
}
