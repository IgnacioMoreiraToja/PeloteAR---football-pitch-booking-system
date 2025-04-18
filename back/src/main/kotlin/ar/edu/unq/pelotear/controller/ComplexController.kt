package ar.edu.unq.pelotear.controller

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.implementations.ComplexServiceImpl
import ar.edu.unq.pelotear.controller.DTOs.ComplexDTO
import ar.edu.unq.pelotear.controller.DTOs.ComplexResponseDTO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/complexes")
class ComplexController(
    private val complexService: ComplexServiceImpl
) {

    @PostMapping(consumes = ["multipart/form-data"])
    @Operation(
        summary = "Create a new complex with image upload",
        description = "Receives complex info and an image file. Converts the image to base64 and stores it with the complex.",
        responses = [
            ApiResponse(
                responseCode = "201",
                description = "Complex created successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = ComplexResponseDTO::class)
                )]
            ),
            ApiResponse(
                responseCode = "400",
                description = "Invalid request data",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = String::class)
                )]
            ),
            ApiResponse(
                responseCode = "500",
                description = "Server error",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = String::class)
                )]
            )
        ]
    )
    fun createComplex(
        @RequestPart("data") @Valid complexDTO: ComplexDTO,
        @RequestPart("image") imageFile: MultipartFile
    ): ResponseEntity<ComplexResponseDTO> {
        val saved = complexService.createComplex(complexDTO, imageFile)
        return ResponseEntity.status(HttpStatus.CREATED).body(saved)
    }

    @Operation(
        summary = "Get all complexes",
        description = "Retrieves the list of all sports complexes.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "List of complexes retrieved successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = ComplexResponseDTO::class)
                )]
            )
        ]
    )
    @GetMapping
    fun getAllComplexes(): List<ComplexResponseDTO> {
        return complexService.getAllComplexes()
    }
}