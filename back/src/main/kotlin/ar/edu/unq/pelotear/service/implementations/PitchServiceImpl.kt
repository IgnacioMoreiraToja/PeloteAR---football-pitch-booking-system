package ar.edu.unq.pelotear.service.implementations

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores.ComplexNotFoundException
import ar.edu.unq.pelotear.controller.DTOs.CreatePitchDTO
import ar.edu.unq.pelotear.errores.PitchNotFoundException
import ar.edu.unq.pelotear.model.Pitch
import ar.edu.unq.pelotear.repositories.ComplexPostgresRepository
import ar.edu.unq.pelotear.repositories.PitchRepository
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
    private val complexRepository: ComplexPostgresRepository,
    private val pitchRepository: PitchRepository,
    private val userService: UserService
): PitchService {

    override fun createPitch(pitchDTO: CreatePitchDTO, imageFile: MultipartFile, userDetails: UserDetails): Pitch {
        val user = userService.findByNickname(userDetails.username)

        val complex = user.id!!.let {
            complexRepository.findByIdAndOwnerId(pitchDTO.complexID, it)
                .orElseThrow{ComplexNotFoundException()}
        }

        val base64Image = imageFile.toBase64()
        val pitch = pitchDTO.toModel(base64Image)

        complex.addPitch(pitch)
        return pitchRepository.save(pitch)
    }

    override fun getPitchById(complexId:Long, pitchId: Long): Pitch {
        return pitchRepository.findPitchInComplex(complexId, pitchId)
            ?: throw PitchNotFoundException()
    }

    override fun getAllPitches(): List<Pitch> =
        pitchRepository.findAll()

    private fun CreatePitchDTO.toModel(imageString: String): Pitch =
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