package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.controller.DTOs.CreatePitchDTO
import ar.edu.unq.pelotear.model.Pitch

interface PitchService {
    fun getAllPitches(): List<Pitch>
    fun getPitchById(complexId: Long, pitchId: Long): Pitch
    fun createPitch(pitchDTO: CreatePitchDTO): Pitch
}