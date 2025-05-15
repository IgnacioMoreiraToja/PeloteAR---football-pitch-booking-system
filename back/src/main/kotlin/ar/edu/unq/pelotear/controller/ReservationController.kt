package ar.edu.unq.pelotear.controller

import ar.edu.unq.pelotear.controller.DTOs.*
import ar.edu.unq.pelotear.service.ReservationService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/shifts")
class ReservationController(
    private val reservationService: ReservationService
) {
    @PostMapping("/reserve")
    @Operation(
        summary = "Create a new shift",
        description = "Receives shift info and returns a shift with id and user.",
        responses = [
            ApiResponse(
                responseCode = "201",
                description = "Shift created successfully",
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
                description = "User not found",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "500",
                description = "Server error",
                content = [Content(schema = Schema(implementation = String::class))]
            )
        ]
    )
    fun createShift(@RequestBody @Valid createReservation: ReservationRequestDTO,
                    @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ReservationResponseDTO> {
        val response = reservationService.createReservation(createReservation, userDetails)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    @Operation(
        summary = "Get all shifts from the user",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Shifts are given",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = ReservationDTO::class)
                )]
            ), ApiResponse(
                responseCode = "401",
                description = "Unauthorized",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = String::class)
                )]
            ), ApiResponse(
                responseCode = "404",
                description = "Pitch, Field or user not found",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = String::class))]
            )
        ]
    )
    fun getAllShiftsFromUser(@AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<List<ReservationDTO>> {
        val reservations = reservationService.getAllShiftsFromUser(userDetails)
        return ResponseEntity.ok(reservations)
    }

    @GetMapping("/{seatId}/{fieldId}")
    @Operation(
        summary = "Get all reservations by its seat id and field id",
        description = "Returns a reservation based on the provided seat ID and field ID.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Reservations found",
                content = [Content(schema = Schema(implementation = ReservationDTO::class))]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Reservations not found",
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
    fun getAllShiftsFromOwner(@AuthenticationPrincipal userDetails: UserDetails,
                                @PathVariable("seatId") seatId: Long,
                                @PathVariable("fieldId") fieldId: Long)
            : ResponseEntity<List<ReservationDTO>> {
        val reservations = reservationService.getAllShiftsFromOwnerBySeatAndFieldFor7Days(userDetails, seatId, fieldId)
        return ResponseEntity.ok(reservations)
    }

    @DeleteMapping("/{reservationId}")
    @Operation(
        summary = "Delete a reservation by its id",
        description = "Deletes a pitch based on the provided seat ID and pitch ID.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Reservation deleted successfully",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Reservation not found",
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
        @PathVariable("reservationId") reservationId: Long,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<List<ReservationDTO>> {
        val response = reservationService.deleteReservationById(reservationId, userDetails)
        return ResponseEntity.ok(response)
    }

}