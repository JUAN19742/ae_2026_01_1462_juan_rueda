package com.pucetec.exam2.services

import com.pucetec.exam2.dto.ParkingSpaceResponse
import com.pucetec.exam2.dto.TicketRequest
import com.pucetec.exam2.dto.TicketResponse
import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.exceptions.ParkingFullException
import com.pucetec.exam2.exceptions.SpaceAlreadyOccupiedException
import com.pucetec.exam2.exceptions.SpaceNotFoundException
import com.pucetec.exam2.exceptions.TicketAlreadyClosedException
import com.pucetec.exam2.exceptions.TicketNotFoundException
import com.pucetec.exam2.mappers.toResponse
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class ParkingService(
    private val parkingSpaceRepository: ParkingSpaceRepository,
    private val ticketRepository: TicketRepository,
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val capacity = 20

    fun getAvailableSpaces(): List<ParkingSpaceResponse> {
        logger.info("Getting available spaces")
        return parkingSpaceRepository.findAllByStatus("AVAILABLE").map { it.toResponse() }
    }

    fun registerEntry(request: TicketRequest): TicketResponse {
        logger.info("Registering entry for plate ${request.licensePlate}")

        val space = parkingSpaceRepository.findById(request.spaceId).orElseThrow {
            SpaceNotFoundException("Space ${request.spaceId} not found")
        }

        val occupiedCount = parkingSpaceRepository.countByStatus("OCCUPIED")
        if (occupiedCount >= capacity) {
            throw ParkingFullException("Parking is full (capacity: $capacity)")
        }

        if (space.status == "OCCUPIED") {
            throw SpaceAlreadyOccupiedException("Space ${request.spaceId} is already occupied")
        }

        val updatedSpace = ParkingSpace(id = space.id, spaceCode = space.spaceCode, status = "OCCUPIED")
        parkingSpaceRepository.save(updatedSpace)

        val savedTicket = ticketRepository.save(Ticket(licensePlate = request.licensePlate, parkingSpace = updatedSpace))
        logger.info("Entry registered - ticket id ${savedTicket.id}")
        return savedTicket.toResponse()
    }

    fun registerExit(ticketId: Long): TicketResponse {
        logger.info("Registering exit for ticket $ticketId")

        val ticket = ticketRepository.findById(ticketId).orElseThrow {
            TicketNotFoundException("Ticket $ticketId not found")
        }

        if (ticket.exitTime != null) {
            throw TicketAlreadyClosedException("Ticket $ticketId is already closed")
        }

        val space = ticket.parkingSpace
        val updatedSpace = ParkingSpace(id = space.id, spaceCode = space.spaceCode, status = "AVAILABLE")
        parkingSpaceRepository.save(updatedSpace)

        val savedTicket = ticketRepository.save(
            Ticket(id = ticket.id, licensePlate = ticket.licensePlate, entryTime = ticket.entryTime, exitTime = LocalDateTime.now(), parkingSpace = updatedSpace)
        )
        logger.info("Exit registered - ticket id $ticketId")
        return savedTicket.toResponse()
    }
}
