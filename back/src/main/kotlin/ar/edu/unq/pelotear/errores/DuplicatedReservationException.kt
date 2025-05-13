package ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores

class DuplicatedReservationException: RuntimeException() {
    override val message: String
        get() = "No puedes jugar dos partidos al mismo tiempo."
}