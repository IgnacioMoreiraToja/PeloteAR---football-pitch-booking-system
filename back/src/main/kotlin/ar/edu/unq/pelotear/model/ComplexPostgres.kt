package ar.edu.unq.pelotear.model

import jakarta.persistence.*

@Entity
@Table(name = "complex")
class ComplexPostgres(
    @Id @GeneratedValue val id: Long? = null,

    var name: String,

    @Lob // Usamos @Lob para campos de tipo TEXT
    @Column(columnDefinition = "TEXT", nullable = false)
    var image: String,

    var address: String, // Lo mismo para 'address'

    var telephone: String,

    var openingHours: String,

    var closingHours: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    var owner: User? = null,

    @OneToMany(
        mappedBy = "complex",
        fetch = FetchType.EAGER,
        cascade = [CascadeType.ALL],
        orphanRemoval = true)
    var pitches: MutableList<Pitch>,

    @OneToMany(mappedBy = "seat", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val reservations: MutableList<Reservation> = mutableListOf()
) {

    constructor() : this("", "", "", "", "", "", null)

    constructor(name: String, image: String, address: String, telephone: String, openingHours: String, closingHours: String, owner: User?) :
            this(
                id = null,
                name = name,
                image = image,
                address = address,
                telephone = telephone,
                openingHours = openingHours,
                closingHours = closingHours,
                owner = owner,
                pitches = mutableListOf()
            )

    fun addPitch(pitch: Pitch) {
        pitch.complex = this
        pitches.add(pitch)
    }

    fun removePitch(pitch: Pitch) {
        pitch.complex = null
        pitches.remove(pitch)
    }
}