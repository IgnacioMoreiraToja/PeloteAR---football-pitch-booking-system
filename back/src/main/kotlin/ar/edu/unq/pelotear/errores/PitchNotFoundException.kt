package ar.edu.unq.pelotear.errores

class PitchNotFoundException: RuntimeException() {
    override val message: String
        get() = "El ID de la cancha no existe"
}