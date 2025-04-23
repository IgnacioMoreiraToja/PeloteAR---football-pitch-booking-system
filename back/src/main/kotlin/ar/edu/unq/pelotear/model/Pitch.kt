package ar.edu.unq.pelotear.model

import jakarta.persistence.*

@Entity
@Table(name = "pitch")
class Pitch(

    @Id
    @GeneratedValue
    val id: Long? = null,

    var name: String = "",

    var price: Double = 0.0,

    var playerCapacity: Int = 0,

    var isIndoor: Boolean = false,

    @Enumerated(EnumType.STRING)
    var surfaceType: Surface = Surface.OTHER,

    var extraComments: String = ""
) {
    init {
        require(price >= 0) { "Price must be non-negative" }
        require(playerCapacity in 3..11) { "Player capacity must be between 3 and 11" }
    }
}
