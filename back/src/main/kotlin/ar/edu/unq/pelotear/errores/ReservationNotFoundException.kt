package ar.edu.unq.pelotear.errores

class ReservationNotFoundException: RuntimeException() {
    override val message: String
        get() = "Esa reserva no existe."
}