package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.controller.DTOs.UpdatePitchDTO
import ar.edu.unq.pelotear.controller.DTOs.PitchRequestDTO
import ar.edu.unq.pelotear.model.Pitch
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.multipart.MultipartFile

interface PitchService {
    fun getAllPitches(): List<Pitch>
    fun findByIdAndComplexId(pitchId: Long, complexId: Long): Pitch
    fun createPitch(pitchDTO: PitchRequestDTO, imageFile: MultipartFile, userDetails: UserDetails): Pitch
    fun updatePitch(complexId: Long, pitchId: Long, pitchDTO: UpdatePitchDTO, imageFile: MultipartFile?, userDetails: UserDetails): Pitch
    fun deletePitchBySeatAndId(seatId: Long, pitchId: Long, userDetails: UserDetails)
}