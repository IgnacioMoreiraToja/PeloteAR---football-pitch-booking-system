package ar.edu.unq.pelotear.model

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.security.crypto.password.PasswordEncoder

@Entity
@Table(name = "users")
class User(@Id @GeneratedValue val id: Long?,
           var nickname: String,
           var name: String,
           var lastname: String,
           var email: String,
           var password: String) {

    constructor() : this(null, "", "", "", "", "")

    constructor(nickname: String, name: String, lastname: String, email: String, password: String) :
            this(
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
}