package com.pucetec.exam2.controllers

import com.pucetec.exam2.dto.ParkingSpaceResponse
import com.pucetec.exam2.dto.TicketRequest
import com.pucetec.exam2.dto.TicketResponse
import com.pucetec.exam2.services.ParkingService
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class ParkingController(
    private val parkingService: ParkingService,
) {
    private val logger = LoggerFactory.getLogger(ParkingController::class.java)

    @GetMapping("/api/spaces/available")
    fun getAvailableSpaces(): List<ParkingSpaceResponse> {
        logger.info("GET available spaces")
        return parkingService.getAvailableSpaces()
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/api/tickets/entry")
    fun registerEntry(@RequestBody request: TicketRequest): TicketResponse {
        logger.info("POST entry")
        return parkingService.registerEntry(request)
    }

    @PutMapping("/api/tickets/{id}/exit")
    fun registerExit(@PathVariable id: Long): TicketResponse {
        logger.info("PUT exit ticket $id")
        return parkingService.registerExit(id)
    }
}
