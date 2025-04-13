package ar.edu.unq.pelotear.errores

class InvalidRefreshTokenException: Exception() {
    override val message: String
        get() = "El token de refresco es inválido o ha expirado. Por favor, inicie sesión nuevamente."
}