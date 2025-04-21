package ar.edu.unq.pelotear.config

import ar.edu.unq.pelotear.model.ComplexMongo
import jakarta.annotation.PostConstruct
import org.springframework.context.annotation.Configuration
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType
import org.springframework.data.mongodb.core.index.GeospatialIndex

@Configuration
open class MongoIndexConfig(
    private val mongoTemplate: MongoTemplate
) {

    @PostConstruct
    fun initIndexes() {
        val indexOps = mongoTemplate.indexOps(ComplexMongo::class.java)
        val index = GeospatialIndex("location")
            .typed(GeoSpatialIndexType.GEO_2DSPHERE)
        indexOps.ensureIndex(index)
    }
}