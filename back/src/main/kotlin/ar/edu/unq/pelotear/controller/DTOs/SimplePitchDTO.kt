package ar.edu.unq.pelotear.controller.DTOs

import ar.edu.unq.pelotear.model.Pitch

data class SimplePitchDTO(
    val id: Long,
    val name: String,
) {
    companion object {
        fun fromModel(pitch: Pitch): SimplePitchDTO {
            return SimplePitchDTO(
                id = pitch.id!!,
                name = pitch.name
            )
        }
    }
}