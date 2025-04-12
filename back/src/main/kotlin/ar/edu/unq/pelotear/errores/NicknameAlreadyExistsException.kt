package ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores
class NicknameAlreadyExistsException: Exception() {
    override val message: String
        get() = "Nickname already exists, try with another!"
}

