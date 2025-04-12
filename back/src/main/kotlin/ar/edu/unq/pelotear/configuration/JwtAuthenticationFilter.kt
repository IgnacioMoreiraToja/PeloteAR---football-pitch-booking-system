package ar.edu.unq.pelotear.ar.edu.unq.pelotear.configuration

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.CustomerUserDetailsService
import ar.edu.unq.pelotear.ar.edu.unq.pelotear.service.TokenService
import ar.edu.unq.pelotear.model.User
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.web.authentication.WebAuthenticationDetails
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val userDetailsService: CustomerUserDetailsService,
    private val tokenService: TokenService
): OncePerRequestFilter() {
    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
        val requestURI = request.requestURI

        // Solo procesar si la ruta no es '/users/register' o '/auth/login'
        if (requestURI.contains("/users/register") || requestURI.contains("/auth/login")) {
            filterChain.doFilter(request, response)
            return
        }

        val authHeader: String? = request.getHeader("Authorization")

        if (authHeader.doesNotContainBearerToken()) {
            filterChain.doFilter(request, response)
            return
        }

        val jwtToken = authHeader!!.extractTokenValue()
        val nickname = tokenService.extractNickname(jwtToken)

        if (nickname != null && SecurityContextHolder.getContext().authentication == null) {
            val foundUser = userDetailsService.loadUserByUsername(nickname)

            if (tokenService.isValid(jwtToken, foundUser)) {
                updateContext(foundUser, request)
            }
        }
        filterChain.doFilter(request, response)
    }

    private fun String?.doesNotContainBearerToken(): Boolean {
        return this != null && !this.startsWith("Bearer ")
    }

    private fun String.extractTokenValue(): String {
        return this.substringAfter("Bearer ")
    }

    private fun updateContext(foundUser: UserDetails, request: HttpServletRequest) {
        val authToken = UsernamePasswordAuthenticationToken(foundUser, null, null)
        authToken.details = WebAuthenticationDetailsSource().buildDetails(request)

        SecurityContextHolder.getContext().authentication = authToken
    }
}