package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.errores.ComplexNotFoundException
import ar.edu.unq.pelotear.controller.DTOs.ComplexDTO
import ar.edu.unq.pelotear.controller.DTOs.ComplexResponseDTO
import ar.edu.unq.pelotear.controller.DTOs.PitchDTO
import ar.edu.unq.pelotear.controller.DTOs.UpdateComplexDTO
import ar.edu.unq.pelotear.model.ComplexMongo
import ar.edu.unq.pelotear.model.ComplexPostgres
import ar.edu.unq.pelotear.repositories.ComplexMongoRepository
import ar.edu.unq.pelotear.repositories.ComplexPostgresRepository
import ar.edu.unq.pelotear.repositories.UserRepository
import ar.edu.unq.pelotear.service.ComplexService
import ar.edu.unq.pelotear.service.GeocodingService
import ar.edu.unq.pelotear.service.UserService
import org.springframework.data.geo.Distance
import org.springframework.data.geo.Metrics
import org.springframework.data.geo.Point
import org.springframework.data.mongodb.core.geo.GeoJsonPoint
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.util.*

@Service
@Transactional
open class ComplexServiceImpl(
    private val userService: UserService,
    private val geocodingService: GeocodingService,
    private val complexPostgresRepository: ComplexPostgresRepository,
    private val complexMongoRepository: ComplexMongoRepository,
    private val userRepository: UserRepository
) : ComplexService {

    override fun createComplex(
        complexDTO: ComplexDTO,
        imageFile: MultipartFile,
        userDetails: UserDetails
    ): ComplexResponseDTO {
        val user = userService.findByNickname(userDetails.username)

        val address = geocodingService.getAddressFromCoordinates(
            complexDTO.latitude,
            complexDTO.longitude
        )

        val base64Image = Base64.getEncoder().encodeToString(imageFile.bytes)

        val complexPostgres = ComplexPostgres(
            name = complexDTO.name,
            image = base64Image,
            address = address,
            telephone = complexDTO.telephone,
            openingHours = complexDTO.openingHours,
            closingHours = complexDTO.closingHours,
            owner = user
        )

        val savedPostgres = complexPostgresRepository.save(complexPostgres)

        val point = GeoJsonPoint(complexDTO.longitude, complexDTO.latitude)
        val complexMongo = ComplexMongo(
            complexId = savedPostgres.id!!,
            location = point
        )
        complexMongoRepository.save(complexMongo)

        user.addComplex(complexPostgres)
        userRepository.save(user)

        return savedPostgres.toResponseDTO()
    }

    override fun getAllComplexes(): List<ComplexResponseDTO> {
        return complexPostgresRepository.findAll().map { it.toResponseDTO() }
    }

    override fun getNearbyComplexes(
        latitude: Double,
        longitude: Double,
        radiusInKm: Double
    ): List<ComplexResponseDTO> {
        val point = Point(longitude, latitude)
        val distance = Distance(radiusInKm, Metrics.KILOMETERS)

        val nearbyMongo = complexMongoRepository.findByLocationNear(point, distance)

        val idsOrderedByDistance = nearbyMongo.map { it.complexId }

        val postgresComplexesMap = complexPostgresRepository
            .findAllById(idsOrderedByDistance)
            .associateBy { it.id }

        return idsOrderedByDistance.mapNotNull { postgresComplexesMap[it] }
            .map { it.toResponseDTO() }
    }

    override fun findByIdAndOwnerId(complexId: Long, ownerId: Long): ComplexPostgres {
        return complexPostgresRepository.findByIdAndOwnerId(complexId, ownerId)
            .orElseThrow{ ComplexNotFoundException() }
    }

    override fun getComplexesByOwner(ownerDetails: UserDetails): List<ComplexResponseDTO> {
        val owner = userService.findByNickname(ownerDetails.username)
        val complexes = complexPostgresRepository.getAllByOwnerIs(owner)
        return complexes.map { it.toResponseDTO() }
    }

    override fun deleteComplexById(complexId: Long, userDetails: UserDetails) {
        val owner = userService.findByNickname(userDetails.username)
        val complex = complexPostgresRepository.findByIdAndOwnerId(complexId, owner.id!!)
            .orElseThrow{ ComplexNotFoundException() }
        complexPostgresRepository.delete(complex)
        complexMongoRepository.deleteByComplexId(complex.id!!)
    }

    private fun ComplexPostgres.toResponseDTO(): ComplexResponseDTO {
        return ComplexResponseDTO(
            id = this.id,
            name = this.name,
            address = this.address,
            telephone = this.telephone,
            openingHours = this.openingHours,
            closingHours = this.closingHours,
            image = this.image,
            pitches = this.pitches.map { pitch -> PitchDTO.fromModel(pitch) }
        )
    }

    override fun updateComplex(
        dto: UpdateComplexDTO,
        imageFile: MultipartFile?,
        userDetails: UserDetails
    ): ComplexResponseDTO {
        val user = userService.findByNickname(userDetails.username)
        val complex = complexPostgresRepository.findByIdAndOwnerId(dto.id, user.id!!)
            .orElseThrow { ComplexNotFoundException() }

        val address = geocodingService.getAddressFromCoordinates(dto.latitude, dto.longitude)
        complex.name = dto.name
        complex.telephone = dto.telephone
        complex.openingHours = dto.openingHours
        complex.closingHours = dto.closingHours
        if (dto.latitude != 0.0 && dto.longitude != 0.0) {
            complex.address = address
            val point = GeoJsonPoint(dto.longitude, dto.latitude)
            val complexMongo = complexMongoRepository.findByComplexId(dto.id)
            complexMongo.location = point
            complexMongoRepository.save(complexMongo)
        }

        if (imageFile != null) {
            val base64Image = Base64.getEncoder().encodeToString(imageFile.bytes)
            complex.image = base64Image
        }

        val updatedPostgres = complexPostgresRepository.save(complex)

        return updatedPostgres.toResponseDTO()
    }
}
