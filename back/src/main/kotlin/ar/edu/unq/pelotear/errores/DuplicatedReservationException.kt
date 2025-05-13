package ar.edu.unq.pelotear.errores

class DuplicatedReservationException : RuntimeException() {
    override val message: String
        get() = "Esa reserva ya fue realizada anteriormente."
}