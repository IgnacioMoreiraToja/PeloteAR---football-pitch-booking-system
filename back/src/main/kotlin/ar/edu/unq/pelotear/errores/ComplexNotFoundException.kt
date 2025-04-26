package ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores

class ComplexNotFoundException: RuntimeException() {
    override val message: String
        get() = "No existe la sede o no pertenece al usuario"
}