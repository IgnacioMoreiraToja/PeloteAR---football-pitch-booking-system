package ar.edu.unq.pelotear.model

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalTime

@Entity
@Table(name = "complex")
class ComplexPostgres(@Id @GeneratedValue val id: Long?,
                      var name: String,
                      var image: String,
                      var address: String,
                      var telephone: String,
                      var openingHours: LocalTime,
                      var closingHours: LocalTime){

    constructor() : this("","", "", "", LocalTime.now(), LocalTime.now())

    constructor(name: String, image: String, address: String, telephone: String, openingHours: LocalTime, closingHours: LocalTime) :
            this(
                id = null,
                name = name,
                image = image,
                address = address,
                telephone = telephone,
                openingHours = openingHours,
                closingHours = closingHours)

}