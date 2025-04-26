package ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores
class NicknameAlreadyExistsException: RuntimeException() {
    override val message: String
        get() = "El nombre de usuario ya existe."
}