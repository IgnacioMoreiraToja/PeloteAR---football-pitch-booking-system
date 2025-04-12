package ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores

class UserNotFoundException : Exception() {
    override val message: String?
        get() = "User not found with the given nickname. Please check the nickname and try again."
}