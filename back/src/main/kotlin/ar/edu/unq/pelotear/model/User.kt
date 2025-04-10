package org.example.ar.edu.unq.pelotear.model

import jakarta.persistence.Entity
import jakarta.persistence.Id

@Entity
class User(@Id val id: Long,
           val name: String,
           val email: String,
           val password: String) {

    constructor() : this(0, "", "", "")

    override fun toString(): String {
        return "User(id=$id, name='$name', email='$email')"
    }

}