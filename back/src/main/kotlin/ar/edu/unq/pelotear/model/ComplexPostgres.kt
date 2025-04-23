package ar.edu.unq.pelotear.model

import jakarta.persistence.*

@Entity
@Table(name = "complex")
class ComplexPostgres(
    @Id @GeneratedValue val id: Long? = null,

    var name: String,

    @Lob // Usamos @Lob para campos de tipo TEXT
    @Column(columnDefinition = "TEXT", nullable = false)
    var image: String,  // Ahora 'image' puede contener textos largos (Base64, por ejemplo)

    var address: String, // Lo mismo para 'address'

    var telephone: String,

    var openingHours: String,

    var closingHours: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    var owner: User? = null,

    @OneToMany(fetch = FetchType.LAZY)
    var pitches: MutableList<Pitch>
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
        pitches.add(pitch)
    }

    fun removePitch(pitch: Pitch) {
        pitches.remove(pitch)
    }
}