package ar.edu.unq.pelotear.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.geo.GeoJsonPoint
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "complex_coordinates")
data class ComplexMongo(
    @Id
    val id: String? = null,      // Mongo seguirá generando ObjectId → String
    val complexId: Long,         // Este es tu FK a Postgres
    val location: GeoJsonPoint
) {
    constructor() : this(
        id = null,
        complexId = 0L,
        location = GeoJsonPoint(0.0, 0.0)
    )

    constructor(complexId: Long, latitude: Double, longitude: Double) : this(
        id = null,
        complexId = complexId,
        location = GeoJsonPoint(longitude, latitude)
    )
}