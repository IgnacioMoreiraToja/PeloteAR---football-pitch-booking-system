package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.controller.DTOs.ComplexDTO
import ar.edu.unq.pelotear.controller.DTOs.ComplexResponseDTO
import ar.edu.unq.pelotear.controller.DTOs.UpdateComplexDTO
import ar.edu.unq.pelotear.model.ComplexPostgres
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.multipart.MultipartFile

interface ComplexService {
    fun createComplex(complexDTO: ComplexDTO, imageFile: MultipartFile, userDetails: UserDetails): ComplexResponseDTO
    fun getAllComplexes(): List<ComplexResponseDTO>
    fun getNearbyComplexes(latitude: Double, longitude: Double, radiusInKm: Double): List<ComplexResponseDTO>
    fun getComplexesByOwner(ownerDetails: UserDetails): List<ComplexResponseDTO>
    fun findByIdAndOwnerId(complexId: Long, ownerId: Long): ComplexPostgres
    fun deleteComplexById(complexId: Long, userDetails: UserDetails)
    fun updateComplex(updateDTO: ar.edu.unq.pelotear.controller.DTOs.UpdateComplexDTO, imageFile: org.springframework.web.multipart.MultipartFile?, userDetails: org.springframework.security.core.userdetails.UserDetails) : ComplexResponseDTO
}