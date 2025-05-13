package ar.edu.unq.pelotear.errores

class ReservationNotFoundException: Exception() {
    override val message: String
        get() = "Esa reserva no existe."
}