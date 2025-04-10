package ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores

class UsuarioExistenteExcepction : Exception() {
    override val message: String?
        get() = "El usuario ya existe"
}