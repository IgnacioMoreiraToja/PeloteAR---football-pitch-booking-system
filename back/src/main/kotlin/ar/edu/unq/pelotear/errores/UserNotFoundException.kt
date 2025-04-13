package ar.edu.unq.pelotear.errores

class UserNotFoundException : Exception() {
    override val message: String
        get() = "Usuario no encontrado. Intente con otro nombre de usuario"
}