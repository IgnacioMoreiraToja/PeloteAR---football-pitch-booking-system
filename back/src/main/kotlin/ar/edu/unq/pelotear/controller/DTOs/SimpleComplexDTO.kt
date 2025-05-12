package ar.edu.unq.pelotear.controller.DTOs

import ar.edu.unq.pelotear.model.ComplexPostgres

data class SimpleComplexDTO(
    val id: Long,
    val name: String,
    val address: String,
) {
    companion object {
        fun fromModel(complex: ComplexPostgres): SimpleComplexDTO {
            return SimpleComplexDTO(
                id = complex.id!!,
                name = complex.name,
                address = complex.address
            )
        }
    }
}
