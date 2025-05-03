package ar.edu.unq.pelotear.controller

import ar.edu.unq.pelotear.service.MatchService
import ar.edu.unq.pelotear.controller.DTOs.ComplexResponseDTO
import ar.edu.unq.pelotear.controller.DTOs.MatchRequestDTO
import ar.edu.unq.pelotear.controller.DTOs.MatchResponseDTO
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/matches")
class MatchController(
    val matchService: MatchService
) {



    @PostMapping
    @Operation(
        summary = "Create a new match",
        description = "Receives match info and returns a match with id and user.",
        responses = [
            ApiResponse(
                responseCode = "201",
                description = "Match created successfully",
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
    fun createPitch(@RequestBody @Valid createMatch: MatchRequestDTO,
                    @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<MatchResponseDTO> {
        val response = matchService.createMatch(createMatch, userDetails)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

}