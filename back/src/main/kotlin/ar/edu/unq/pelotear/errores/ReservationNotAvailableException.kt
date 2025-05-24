package ar.edu.unq.pelotear.errores

class ReservationNotAvailableException : RuntimeException() {
    override val message: String
        get() = "Ese turno ya fue reservado por otro usuario."
}