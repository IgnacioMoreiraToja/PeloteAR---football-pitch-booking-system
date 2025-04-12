package ar.edu.unq.pelotear.controller.DTOs

import io.swagger.v3.oas.annotations.media.Schema

data class RefreshTokenDTO(
    @Schema(name = "token", description = "Refresh token to obtain a new access token. It is valid for 1 day.")
    val token: String
)
