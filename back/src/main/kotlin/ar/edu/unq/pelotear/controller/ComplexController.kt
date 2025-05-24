package ar.edu.unq.pelotear.controller

import ar.edu.unq.pelotear.controller.DTOs.ComplexDTO
import ar.edu.unq.pelotear.controller.DTOs.ComplexResponseDTO
import ar.edu.unq.pelotear.controller.DTOs.UpdateComplexDTO
import ar.edu.unq.pelotear.service.ComplexService
import ar.edu.unq.pelotear.service.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/complexes")
class ComplexController(
    private val complexService: ComplexService,
    private val userService : UserService
) {

    @DeleteMapping("/{seatId}")
    @Operation(
        summary = "Delete a complex by ID",
        description = "Deletes a complex based on the provided ID if the authenticated user is the owner.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Complex deleted successfully",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Complex not found",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "403",
                description = "Forbidden: User is not the owner",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "500",
                description = "Server error",
                content = [Content(schema = Schema(implementation = String::class))]
            )
        ]
    )
    fun deleteComplexById(
        @PathVariable("seatId") seatId: Long,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<String> {
        complexService.deleteComplexById(seatId, userDetails)
        return ResponseEntity.ok("Sede eliminada correctamente.")
    }

    @PostMapping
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
                responseCode = "401",
                description = "Unauthorized",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "400",
                description = "Invalid request data",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "500",
                description = "Server error",
                content = [Content(schema = Schema(implementation = String::class))]
            )
        ]
    )
    fun createComplex(
        @RequestPart("data") @Valid complexDTO: ComplexDTO,
        @RequestPart("image") imageFile: MultipartFile,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ComplexResponseDTO> {
        val response = complexService.createComplex(complexDTO, imageFile, userDetails)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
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
    fun getAllComplexes(): List<ComplexResponseDTO> {
        return complexService.getAllComplexes()
    }

    @GetMapping("/near")
    @Operation(
        summary = "Get nearby complexes by location",
        description = "Retrieves the list of complexes within a given radius (in km) around the specified latitude and longitude.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Nearby complexes retrieved successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = ComplexResponseDTO::class)
                )]
            )
        ]
    )
    fun getNearbyComplexes(
        @Parameter(description = "Latitude of the search center", example = "-34.6037")
        @RequestParam latitude: Double,

        @Parameter(description = "Longitude of the search center", example = "-58.3816")
        @RequestParam longitude: Double,

        @Parameter(description = "Search radius in kilometers", example = "5.0")
        @RequestParam(required = false, defaultValue = "5.0") radiusInKm: Double
    ): ResponseEntity<List<ComplexResponseDTO>> {
        val nearby = complexService.getNearbyComplexes(latitude, longitude, radiusInKm)
        return ResponseEntity.ok(nearby)
    }

    @GetMapping("/owner")
    @Operation(
        summary = "Get complexes by owner ID",
        description = "Retrieves the list of complexes owned by a specific user.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Complexes retrieved successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = ComplexResponseDTO::class)
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Owner not found",
                content = [Content(schema = Schema(implementation = String::class))]
            )
        ]
    )
    fun getComplexesByOwner(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<List<ComplexResponseDTO>> {
        val complexes = complexService.getComplexesByOwner(userDetails)
        return ResponseEntity.ok(complexes)
    }

    @PatchMapping("/edit")
    @Operation(
        summary = "Edit an existing complex",
        description = "Allows the owner to update name, location, hours, phone, and image of a complex",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Complex updated successfully",
                content = [Content(schema = Schema(implementation = ComplexResponseDTO::class))]
            ),
            ApiResponse(
                responseCode = "400",
                description = "Invalid data or user not owner",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Complex not found",
                content = [Content(schema = Schema(implementation = String::class))]
            )
        ]
    )
    fun updateComplex(
        @RequestPart("data") @Valid updateDTO: UpdateComplexDTO,
        @RequestPart("image", required = false) imageFile: MultipartFile?,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ComplexResponseDTO> {
        val response = complexService.updateComplex(updateDTO, imageFile, userDetails)
        return ResponseEntity.status(HttpStatus.OK).body(response)
    }

}