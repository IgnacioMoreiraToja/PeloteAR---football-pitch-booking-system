package ar.edu.unq.pelotear.controller.DTOs

import ar.edu.unq.pelotear.model.Pitch
import ar.edu.unq.pelotear.model.Surface

data class PitchDTO(
    val complexId: Long,
    val id: Long,
    val name: String,
    val image: String,
    val playerCapacity: Int,
    val surfaceType: Surface,
    val isIndoor: Boolean,
    val price: Double,
    val shifts: List<ShiftDTO>,
    val extraComments: String
) {
    companion object {
        fun fromModel(pitch: Pitch, shifts: List<ShiftDTO>): PitchDTO {
            return PitchDTO(
                complexId = pitch.complex!!.id!!,
                id = pitch.id!!,
                name = pitch.name,
                image = pitch.image,
                playerCapacity = pitch.playerCapacity,
                surfaceType = pitch.surfaceType,
                isIndoor = pitch.isIndoor,
                price = pitch.price,
                shifts = shifts,
                extraComments = pitch.extraComments
            )
        }
    }}