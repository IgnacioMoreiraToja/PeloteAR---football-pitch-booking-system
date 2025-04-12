package ar.edu.unq.pelotear.service

import ar.edu.unq.pelotear.controller.DTOs.CreateUserDTO
import ar.edu.unq.pelotear.controller.DTOs.LoginUserDTO
import ar.edu.unq.pelotear.model.TokensWrapped
import ar.edu.unq.pelotear.model.User

interface AuthenticationService {
    fun getTokens(loginRequest: LoginUserDTO): TokensWrapped
    fun refreshToken(token: String): TokensWrapped
    fun registerUser(user: User): Pair<User, TokensWrapped>
}