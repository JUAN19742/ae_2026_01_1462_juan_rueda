package com.pucetec.exam2.exceptions

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(SpaceNotFoundException::class)
    fun handleSpaceNotFound(e: SpaceNotFoundException): ResponseEntity<ExceptionResponse> =
        ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ExceptionResponse(e.message ?: "Space not found", "ParkingService"))

    @ExceptionHandler(TicketNotFoundException::class)
    fun handleTicketNotFound(e: TicketNotFoundException): ResponseEntity<ExceptionResponse> =
        ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ExceptionResponse(e.message ?: "Ticket not found", "ParkingService"))

    @ExceptionHandler(ParkingFullException::class)
    fun handleParkingFull(e: ParkingFullException): ResponseEntity<ExceptionResponse> =
        ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ExceptionResponse(e.message, "ParkingService"))

    @ExceptionHandler(SpaceAlreadyOccupiedException::class)
    fun handleSpaceOccupied(e: SpaceAlreadyOccupiedException): ResponseEntity<ExceptionResponse> =
        ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ExceptionResponse(e.message, "ParkingService"))

    @ExceptionHandler(TicketAlreadyClosedException::class)
    fun handleTicketClosed(e: TicketAlreadyClosedException): ResponseEntity<ExceptionResponse> =
        ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ExceptionResponse(e.message, "ParkingService"))
}

data class ExceptionResponse(
    val message: String,
    val source: String,
    val timestamp: LocalDateTime = LocalDateTime.now(),
)
