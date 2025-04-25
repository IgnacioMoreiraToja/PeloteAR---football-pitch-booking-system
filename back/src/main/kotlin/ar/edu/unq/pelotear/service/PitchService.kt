package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.controller.DTOs.CreatePitchDTO
import ar.edu.unq.pelotear.model.Pitch
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.multipart.MultipartFile

interface PitchService {
    fun getAllPitches(): List<Pitch>
    fun getPitchById(complexId: Long, pitchId: Long): Pitch
    fun createPitch(pitchDTO: CreatePitchDTO, imageFile: MultipartFile, userDetails: UserDetails): Pitch
}