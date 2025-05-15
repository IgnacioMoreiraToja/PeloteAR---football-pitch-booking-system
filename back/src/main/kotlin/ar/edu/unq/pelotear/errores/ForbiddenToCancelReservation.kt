package ar.edu.unq.pelotear.errores

class ForbiddenToCancelReservation: Exception() {
    override val message: String
        get() = "No puedes cancelar una reserva si faltan menos de 3 horas para el partido."
}