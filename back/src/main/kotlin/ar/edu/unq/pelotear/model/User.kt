package ar.edu.unq.pelotear.model

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "users")
class User(@Id val id: String,
           val name: String,
           val email: String,
           val password: String) {

    constructor() : this("", "", "", "")

    override fun toString(): String {
        return "User(id=$id, name='$name', email='$email')"
    }

}