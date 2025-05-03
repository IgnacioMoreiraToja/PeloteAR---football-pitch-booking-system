package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.controller.DTOs.UpdatePitchDTO
import ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores.ComplexNotFoundException
import ar.edu.unq.pelotear.controller.DTOs.PitchRequestDTO
import ar.edu.unq.pelotear.errores.PitchNotFoundException
import ar.edu.unq.pelotear.model.Pitch
import ar.edu.unq.pelotear.repositories.ComplexPostgresRepository
import ar.edu.unq.pelotear.repositories.PitchRepository
import ar.edu.unq.pelotear.service.ComplexService
import ar.edu.unq.pelotear.service.PitchService
import ar.edu.unq.pelotear.service.UserService
import jakarta.transaction.Transactional
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.util.*

@Service
@Transactional
open class PitchServiceImpl(
    private val complexService: ComplexService,
    private val pitchRepository: PitchRepository,
    private val userService: UserService,
    private val complexPostgresRepository: ComplexPostgresRepository,
): PitchService {

    override fun createPitch(pitchDTO: PitchRequestDTO, imageFile: MultipartFile, userDetails: UserDetails): Pitch {
        val user = userService.findByNickname(userDetails.username)

        val complex = user.id!!.let {
            complexService.findByIdAndOwnerId(pitchDTO.complexID, it)
        }

        val base64Image = imageFile.toBase64()
        val pitch = pitchDTO.toModel(base64Image)

        complex.addPitch(pitch)
        return pitchRepository.save(pitch)
    }

    override fun findByIdAndComplexId(pitchId: Long, complexId: Long): Pitch {
        return pitchRepository.findByIdAndComplexId(pitchId, complexId)
            .orElseThrow{ PitchNotFoundException() }
    }


    override fun getAllPitches(): List<Pitch> =
        pitchRepository.findAll()

    override fun updatePitch(complexId: Long, pitchId: Long, pitchDTO: UpdatePitchDTO, imageFile: MultipartFile?, userDetails: UserDetails): Pitch {
        val user = userService.findByNickname(userDetails.username)
        val complex = complexService.findByIdAndOwnerId(complexId, user.id!!)

        var pitch = this.findByIdAndComplexId(pitchId, complexId)
        pitch.apply {
            name = pitchDTO.name
            playerCapacity = pitchDTO.playerCapacity
            price = pitchDTO.price
            surfaceType = pitchDTO.surfaceType
            isIndoor = pitchDTO.isIndoor
            extraComments = pitchDTO.extraComments
        }

        if (imageFile != null && !imageFile.isEmpty) {
            pitch.image = imageFile.toBase64()
        }

        return pitchRepository.save(pitch)
    }

    override fun deletePitchBySeatAndId(seatId: Long, pitchId: Long, userDetails: UserDetails) {
        val owner = userService.findByNickname(userDetails.username)

        val pitch = pitchRepository.findByIdAndComplexId(pitchId, seatId)
            .orElseThrow{ PitchNotFoundException() }

        val complex = complexPostgresRepository.findByIdAndOwnerId(seatId, owner.id!!)
            .orElseThrow{ ComplexNotFoundException() }

        pitchRepository.deleteByIdAndComplexId(pitch.id!!, complex.id!!);
    }

    private fun PitchRequestDTO.toModel(imageString: String): Pitch =
        Pitch(
            name = this.name,
            playerCapacity = this.playerCapacity,
            image = imageString,
            surfaceType = this.surfaceType,
            isIndoor = this.isIndoor,
            price = this.price,
            extraComments = this.extraComments
        )

    fun MultipartFile.toBase64(): String =
        Base64.getEncoder().encodeToString(this.bytes)
}