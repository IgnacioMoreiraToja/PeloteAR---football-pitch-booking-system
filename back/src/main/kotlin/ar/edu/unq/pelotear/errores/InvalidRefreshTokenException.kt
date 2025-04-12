package ar.edu.unq.pelotear.errores

class InvalidRefreshTokenException: Exception() {
    override val message: String
        get() = "Refresh token has been expired"
}