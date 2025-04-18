package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.model.ComplexPostgres
import ar.edu.unq.pelotear.controller.DTOs.ComplexDTO
import ar.edu.unq.pelotear.controller.DTOs.ComplexResponseDTO
import org.springframework.web.multipart.MultipartFile

interface ComplexService {

    fun createComplex(dto: ComplexDTO, image: MultipartFile): ComplexResponseDTO

    fun getAllComplexes(): List<ComplexResponseDTO>

}