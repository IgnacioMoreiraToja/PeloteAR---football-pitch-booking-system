package ar.edu.unq.pelotear.model

import com.mongodb.client.model.geojson.Point
import com.mongodb.client.model.geojson.Position
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "complex_coordinates")
class ComplexMongo(
    @Id val id: String? = null,
    val complexId: Long,
    val coordinates: Point
) {
    constructor() : this(
        complexId = 0,
        coordinates = Point(Position(0.0, 0.0))
    )

    constructor(complexId: Long, latitude: Double, longitude: Double) : this(
        complexId = complexId,
        coordinates = Point(Position(longitude, latitude))
    )
}