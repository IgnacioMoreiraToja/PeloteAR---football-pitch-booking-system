package ar.edu.unq.pelotear.ar.edu.unq.pelotear.controller.DTOs

import ar.edu.unq.pelotear.model.Surface

data class UpdatePitchDTO(
    val name: String,
    val playerCapacity: Int,
    val surfaceType: Surface,
    val isIndoor: Boolean,
    val price: Double,
    val extraComments: String
)
