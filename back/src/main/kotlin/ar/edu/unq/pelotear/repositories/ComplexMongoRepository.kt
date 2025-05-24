package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.ComplexMongo

import org.springframework.data.geo.Distance
import org.springframework.data.geo.Point
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface ComplexMongoRepository : MongoRepository<ComplexMongo, String> {

    fun findByLocationNear(location: Point, distance: Distance): List<ComplexMongo>
    fun deleteByComplexId (complexId: Long)
    fun findByComplexId(complexId: Long) : ComplexMongo
}