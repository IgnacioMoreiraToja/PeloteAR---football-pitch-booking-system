package ar.edu.unq.pelotear.model

import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import org.springframework.security.crypto.password.PasswordEncoder

@Entity
@Table(name = "users")
class User(
    @Id @GeneratedValue val id: Long? = null,
    var nickname: String,
    var name: String,
    var lastname: String,
    var email: String,
    var password: String,

    @OneToMany(mappedBy = "owner", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    val complexes: MutableList<ComplexPostgres> = mutableListOf()
) {

    constructor() : this(null, "", "", "", "", "")

    constructor(
        nickname: String,
        name: String,
        lastname: String,
        email: String,
        password: String
    ) : this(
        id = null,
        nickname = nickname,
        name = name,
        lastname = lastname,
        email = email,
        password = password
    )

    fun encodePassword(encoder: PasswordEncoder) {
        this.password = encoder.encode(password)
    }

    fun addComplex(complex: ComplexPostgres) {
        this.complexes.add(complex)
    }
}