package ar.edu.unq.pelotear.controller

import MatchDTO
import MatchService
import ar.edu.unq.pelotear.model.Match
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import ar.edu.unq.pelotear.service.UserService

@RestController
@RequestMapping("/matches")
class MatchController(
    private val matchService: MatchService,
    private val userService: UserService
) {

    @PostMapping
    @Operation(
        summary = "Create a new match",
        description = "Receives match information and creates a new match.",
        responses = [
            ApiResponse(
                responseCode = "201",
                description = "Match created successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = MatchDTO::class)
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
    fun createMatch(
        @RequestBody @Valid matchDTO: MatchDTO,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<MatchDTO> {
        val match = matchService.createMatch(matchDTO.toModel(userDetails))
        return ResponseEntity.ok(match.toDTO())
    }

    @PutMapping("/{matchId}")
    @Operation(
        summary = "Update an existing match",
        description = "Receives match information and updates an existing match.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Match updated successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = MatchDTO::class)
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
                description = "Match not found",
                content = [Content(schema = Schema(implementation = String::class))]
            ),
            ApiResponse(
                responseCode = "500",
                description = "Server error",
                content = [Content(schema = Schema(implementation = String::class))]
            )
        ]
    )

    private fun MatchDTO.toModel(userDetails: UserDetails): Match {
        val user = userService.findByNickname(userDetails.username)
        return Match(
            id = this.id,
            user = user,
            date = this.date,
            seat = this.seat,
            goals = this.goals,
            assists = this.assists,
            localTeamGoals = this.localTeamGoals,
            visitorTeamGoals = this.visitorTeamGoals
        )
    }

    private fun Match.toDTO(): MatchDTO {
        return MatchDTO(
            id = this.id!!,
            userId = this.user!!.id!!,
            date = this.date,
            seat = this.seat,
            goals = this.goals,
            assists = this.assists,
            localTeamGoals = this.localTeamGoals,
            visitorTeamGoals = this.visitorTeamGoals,
        )
    }
}