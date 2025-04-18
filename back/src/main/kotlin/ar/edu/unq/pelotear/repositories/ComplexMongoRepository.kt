package ar.edu.unq.pelotear.repositories

import ar.edu.unq.pelotear.model.ComplexMongo
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface ComplexMongoRepository : MongoRepository<ComplexMongo, String> {
}