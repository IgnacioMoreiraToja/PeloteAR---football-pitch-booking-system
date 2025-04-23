package ar.edu.unq.pelotear.ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.model.Pitch

interface PitchService {
    fun getAllPitches(): List<Pitch>
    fun getPitchById(id: Long): Pitch
    fun createPitch(pitchDTO: Pitch): Pitch
    fun updatePitch(id: Long, pitch: Pitch): Pitch
    fun deletePitch(id: Long)
}