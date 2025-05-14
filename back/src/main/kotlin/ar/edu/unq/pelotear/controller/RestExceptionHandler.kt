package ar.edu.unq.pelotear.controller

import ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores.ComplexNotFoundException
import ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores.DuplicatedReservationException
import ar.edu.unq.pelotear.ar.edu.unq.pelotear.errores.NicknameAlreadyExistsException
import ar.edu.unq.pelotear.errores.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import java.time.LocalDateTime

data class ApiError(
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val status: Int,
    val error: String,
    val message: String?,
    val path: String? = null
)

@ControllerAdvice
class RestExceptionHandler {

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler
    fun handleMethodArgumentNotValidException(ex: MethodArgumentNotValidException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(IllegalStateException::class)
    fun handleIllegalState(ex: IllegalStateException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.CONFLICT)
    }

    @ExceptionHandler(InvalidRefreshTokenException::class)
    fun handleInvalidRefreshToken(ex: InvalidRefreshTokenException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.UNAUTHORIZED)
    }

    @ExceptionHandler(ForbiddenToCancelReservation::class)
    fun handleForbiddenToCancelReservation(ex: ForbiddenToCancelReservation): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.FORBIDDEN)
    }

    @ExceptionHandler(NicknameAlreadyExistsException::class)
    fun handleNicknameExists(ex: NicknameAlreadyExistsException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.CONFLICT)
    }

    @ExceptionHandler(ReservationNotFoundException::class)
    fun handleReservationNotFound(ex: ReservationNotFoundException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.NOT_FOUND)
    }


    @ExceptionHandler(ComplexNotFoundException::class)
    fun handleComplexNotFound(ex: ComplexNotFoundException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFound(ex: UserNotFoundException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.NOT_FOUND)
    }


    @ExceptionHandler(PitchNotFoundException::class)
    fun handlePitchNotFound(ex: PitchNotFoundException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(DuplicatedReservationException::class)
    fun handleDuplicatedReservation(ex: DuplicatedReservationException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.CONFLICT)
    }

    @ExceptionHandler(DuplicatedMatchRegisterException::class)
    fun handleDuplicatedMatchRegister(ex: DuplicatedMatchRegisterException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.CONFLICT)
    }

    @ExceptionHandler
    fun handleBadCredentials(ex: BadCredentialsException): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<ApiError> {
        return buildErrorResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR)
    }

    private fun buildErrorResponse(ex: Exception, status: HttpStatus): ResponseEntity<ApiError> {
        val error = ApiError(
            status = status.value(),
            error = status.reasonPhrase,
            message = ex.message
        )
        return ResponseEntity(error, status)
    }
}
