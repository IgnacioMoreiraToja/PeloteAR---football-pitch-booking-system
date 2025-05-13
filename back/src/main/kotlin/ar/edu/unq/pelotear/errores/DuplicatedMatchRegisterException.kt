package ar.edu.unq.pelotear.errores

class DuplicatedMatchRegisterException : Exception() {
    override val message: String
        get() = "Ya existe un registro de partido creado para esa reserva."
}