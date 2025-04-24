package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores.ComplexNotFoundException
import ar.edu.unq.pelotear.controller.DTOs.CreatePitchDTO
import ar.edu.unq.pelotear.errores.PitchNotFoundException
import ar.edu.unq.pelotear.model.Pitch
import ar.edu.unq.pelotear.repositories.ComplexPostgresRepository
import ar.edu.unq.pelotear.repositories.PitchRepository
import ar.edu.unq.pelotear.service.PitchService
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service

@Service
@Transactional
open class PitchServiceImpl(
    private val complexRepository: ComplexPostgresRepository,
    private val pitchRepository: PitchRepository
): PitchService {

    override fun createPitch(pitchDTO: CreatePitchDTO): Pitch {
        val complex = complexRepository.findById(pitchDTO.complexID)
            .orElseThrow{ComplexNotFoundException()}

        val pitch = pitchDTO.toModel()

        complex.addPitch(pitch)
        complexRepository.save(complex)

        return pitch
    }

    override fun getPitchById(complexId:Long, pitchId: Long): Pitch {
        return pitchRepository.findPitchInComplex(complexId, pitchId)
            ?: throw PitchNotFoundException()
    }

    override fun getAllPitches(): List<Pitch> =
        pitchRepository.findAll()

    private fun CreatePitchDTO.toModel(): Pitch =
        Pitch(
            name = this.name,
            playerCapacity = this.playerCapacity,
            //TODO agregar image
            surfaceType = this.surfaceType,
            isIndoor = this.isIndoor,
            price = this.price,
            extraComments = this.extraComments
        )
}