package ar.edu.unq.pelotear.configuration

import ar.edu.unq.pelotear.service.TokenService
import ar.edu.unq.pelotear.service.implementations.CustomerUserDetailsServiceImpl
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
@Component
class JwtAuthenticationFilter(
    private val userDetailsService: CustomerUserDetailsServiceImpl,
    private val tokenService: TokenService
): OncePerRequestFilter() {
    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
        val requestURI = request.requestURI

        // Lista de rutas públicas que deben permitirse sin autenticación
        val publicPaths = listOf(
            "/users/register",
            "/auth/login",
            "/auth/refresh",
            "/swagger-ui",
            "/swagger-ui/",
            "/swagger-ui/index.html",
            "/v3/api-docs",
            "/error"
        )

        // Verificar si la ruta actual es pública
        if (publicPaths.any { requestURI.startsWith(it) }) {
            filterChain.doFilter(request, response)
            return
        }

        val authHeader: String? = request.getHeader("Authorization")

        // Si no hay encabezado de autorización o no comienza con "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response)
            return
        }

        val jwtToken = authHeader.substring(7) // Extrae el token después de "Bearer "
        val nickname = tokenService.extractNickname(jwtToken)

        if (nickname != null && SecurityContextHolder.getContext().authentication == null) {
            val foundUser = userDetailsService.loadUserByUsername(nickname)

            if (tokenService.isValid(jwtToken, foundUser)) {
                updateContext(foundUser, request)
            }
        }
        filterChain.doFilter(request, response)
    }

    private fun updateContext(foundUser: UserDetails, request: HttpServletRequest) {
        val authToken = UsernamePasswordAuthenticationToken(foundUser, null, foundUser.authorities)
        authToken.details = WebAuthenticationDetailsSource().buildDetails(request)

        SecurityContextHolder.getContext().authentication = authToken
    }
}