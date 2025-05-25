package ar.edu.unq.pelotear.configuration

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
open class CorsConfig {

    @Bean
    open fun corsConfigurationSource(): CorsConfigurationSource {
        val corsConfig = CorsConfiguration()

        corsConfig.allowedOrigins = listOf("http://localhost:5173")
        corsConfig.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
        corsConfig.allowedHeaders = listOf(
            "Authorization",
            "Refresh-Token",
            "Content-Type",
            "Accept",
            "Origin",
            "X-Requested-With"
        )
        corsConfig.exposedHeaders = listOf("Authorization", "Refresh-Token")
        corsConfig.allowCredentials = false
        corsConfig.maxAge = 3600L

        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", corsConfig)
        return source
    }
}