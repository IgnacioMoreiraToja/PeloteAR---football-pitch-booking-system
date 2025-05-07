package ar.edu.unq.pelotear.ar.edu.unq.pelotear.controller

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.controller.DTOs.UpdatePitchDTO
import ar.edu.unq.pelotear.controller.DTOs.ComplexResponseDTO
import ar.edu.unq.pelotear.controller.DTOs.PitchRequestDTO
import ar.edu.unq.pelotear.controller.DTOs.PitchDTO
import ar.edu.unq.pelotear.model.Pitch
import ar.edu.unq.pelotear.service.PitchService
import ar.edu.unq.pelotear.utils.generateShiftsWithDates
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.time.LocalTime

@RestController
@RequestMapping("/pitch")
class PitchController(
    val pitchService: PitchService
) {

    @DeleteMapping("/{seatId}/{pitchId}")
    @Operation(
        summary = "Delete a pitch by seat and pitch ID",
        description = "Deletes a pitch based on the provided seat ID and pitch ID.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Pitch deleted successfully",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Pitch not found",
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
    fun deletePitchBySeatAndId(
        @PathVariable("seatId") seatId: Long,
        @PathVariable("pitchId") pitchId: Long,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<String> {
        pitchService.deletePitchBySeatAndId(seatId, pitchId, userDetails)
        return ResponseEntity.ok("Cancha eliminada correctamente")
    }

    @PostMapping
    @Operation(
        summary = "Create a new pitch with image for a complex",
        description = "Receives pitch info, a complex and an image file. Converts the image to base64 and stores it with the pitch.",
        responses = [
            ApiResponse(
                responseCode = "201",
                description = "Pitch created successfully",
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
                responseCode = "404",
                description = "User or Complex not found",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "500",
                description = "Server error",
                content = [Content(schema = Schema(implementation = String::class))]
            )
        ]
    )
    fun createPitch(@RequestPart("data") @Valid createPitch: PitchRequestDTO,
                    @RequestPart("image") imageFile: MultipartFile,
                    @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<PitchDTO> {
        val pitch = pitchService.createPitch(createPitch, imageFile, userDetails)
        return ResponseEntity.ok(pitch.toDTO())
    }

    @PutMapping("/{complexId}/{pitchId}")
    @Operation(
        summary = "Updates the pitch",
        description = "Receives pitch info, a complex and an image file. Converts the image to base64 and stores it with the existing pitch.",
        responses = [
            ApiResponse(
                responseCode = "201",
                description = "Pitch updated successfully",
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
                responseCode = "404",
                description = "User, Complex or Pitch not found",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "500",
                description = "Server error",
                content = [Content(schema = Schema(implementation = String::class))]
            )
        ]
    )
    fun updatePitch(
        @PathVariable("complexId") complexId: Long,
        @PathVariable("pitchId") pitchId: Long,
        @RequestPart("data") @Valid updatePitch: UpdatePitchDTO,
        @RequestPart("image", required = false) imageFile: MultipartFile?,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<PitchDTO> {
        val pitch = pitchService.updatePitch(complexId, pitchId, updatePitch, imageFile, userDetails)
        return ResponseEntity.ok(pitch.toDTO())
    }

    private fun Pitch.toDTO(): PitchDTO {
        val openingTime = LocalTime.parse(this.complex!!.openingHours)
        val closingTime = LocalTime.parse(this.complex!!.closingHours)
        val shifts = generateShiftsWithDates(openingTime, closingTime)

        return PitchDTO(
            complexId = this.complex?.id!!,
            id = this.id!!,
            name = this.name,
            image = this.image,
            playerCapacity = this.playerCapacity,
            surfaceType = this.surfaceType,
            isIndoor = this.isIndoor,
            price = this.price,
            shifts = shifts,
            extraComments = this.extraComments,
        )
    }
}