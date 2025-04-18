package ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.implementations


import ar.edu.unq.pelotear.controller.DTOs.ComplexResponseDTO
import ar.edu.unq.pelotear.model.ComplexPostgres
import ar.edu.unq.pelotear.model.ComplexMongo
import ar.edu.unq.pelotear.repositories.ComplexMongoRepository
import ar.edu.unq.pelotear.repositories.ComplexPostgresRepository
import ar.edu.unq.pelotear.service.ComplexService
import ar.edu.unq.pelotear.controller.DTOs.ComplexDTO
import com.mongodb.client.model.geojson.Point
import com.mongodb.client.model.geojson.Position
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.util.Base64

@Service
class ComplexServiceImpl(
    private val complexPostgresRepository: ComplexPostgresRepository,
    private val complexMongoRepository: ComplexMongoRepository,
    private val geocodingService: GeocodingServiceImpl
) : ComplexService {

    override fun createComplex(dto: ComplexDTO, image: MultipartFile): ComplexResponseDTO {
        val address = geocodingService.getAddressFromCoordinates(dto.latitude, dto.longitude)
        val base64Image = Base64.getEncoder().encodeToString(image.bytes)

        val complex = ComplexPostgres(
            id = null,
            name = dto.name,
            image = base64Image,
            address = address,
            telephone = dto.telephone,
            openingHours = dto.openingHours,
            closingHours = dto.closingHours
        )

        val saved = complexPostgresRepository.save(complex)

        val point = Point(Position(dto.longitude, dto.latitude))
        val complexMongo = ComplexMongo(complexId = saved.id!!, coordinates = point)
        complexMongoRepository.save(complexMongo)

        return saved.toResponseDTO()
    }

    override fun getAllComplexes(): List<ComplexResponseDTO> {
        return complexPostgresRepository.findAll().map { it.toResponseDTO() }
    }

    private fun ComplexPostgres.toResponseDTO(): ComplexResponseDTO {
        return ComplexResponseDTO(
            id = this.id,
            name = this.name,
            image = this.image,
            address = this.address,
            telephone = this.telephone,
            openingHours = this.openingHours,
            closingHours = this.closingHours
        )
    }
}