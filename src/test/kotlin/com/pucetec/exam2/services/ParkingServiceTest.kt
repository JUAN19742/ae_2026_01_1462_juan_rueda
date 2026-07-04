package com.pucetec.exam2.services

import com.pucetec.exam2.dto.TicketRequest
import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.exceptions.ParkingFullException
import com.pucetec.exam2.exceptions.SpaceAlreadyOccupiedException
import com.pucetec.exam2.exceptions.SpaceNotFoundException
import com.pucetec.exam2.exceptions.TicketAlreadyClosedException
import com.pucetec.exam2.exceptions.TicketNotFoundException
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.time.LocalDateTime
import java.util.Optional
import kotlin.test.Test
import kotlin.test.assertEquals

@ExtendWith(MockitoExtension::class)
class ParkingServiceTest {

    @Mock
    private lateinit var parkingSpaceRepository: ParkingSpaceRepository

    @Mock
    private lateinit var ticketRepository: TicketRepository

    @InjectMocks
    private lateinit var parkingService: ParkingService

    private val availableSpace = ParkingSpace(id = 1L, spaceCode = "SPACE-1", status = "AVAILABLE")
    private val occupiedSpace = ParkingSpace(id = 1L, spaceCode = "SPACE-1", status = "OCCUPIED")

    @Test
    fun `getAvailableSpaces should return list of available spaces`() {
        // arrange
        `when`(parkingSpaceRepository.findAllByStatus("AVAILABLE")).thenReturn(listOf(availableSpace))
        // act
        val result = parkingService.getAvailableSpaces()
        // assert
        assertEquals(1, result.size)
        assertEquals("SPACE-1", result[0].spaceCode)
    }

    @Test
    fun `registerEntry should throw SpaceNotFoundException when space does not exist`() {
        // arrange
        val request = TicketRequest(licensePlate = "ABC-123", spaceId = 99L)
        `when`(parkingSpaceRepository.findById(99L)).thenReturn(Optional.empty())
        // act & assert
        assertThrows<SpaceNotFoundException> { parkingService.registerEntry(request) }
    }

    @Test
    fun `registerEntry should throw ParkingFullException when capacity is reached`() {
        // arrange
        val request = TicketRequest(licensePlate = "ABC-123", spaceId = 1L)
        `when`(parkingSpaceRepository.findById(1L)).thenReturn(Optional.of(availableSpace))
        `when`(parkingSpaceRepository.countByStatus("OCCUPIED")).thenReturn(20L)
        // act & assert
        assertThrows<ParkingFullException> { parkingService.registerEntry(request) }
    }

    @Test
    fun `registerEntry should throw SpaceAlreadyOccupiedException when space is occupied`() {
        // arrange
        val request = TicketRequest(licensePlate = "ABC-123", spaceId = 1L)
        `when`(parkingSpaceRepository.findById(1L)).thenReturn(Optional.of(occupiedSpace))
        `when`(parkingSpaceRepository.countByStatus("OCCUPIED")).thenReturn(5L)
        // act & assert
        assertThrows<SpaceAlreadyOccupiedException> { parkingService.registerEntry(request) }
    }

    @Test
    fun `registerEntry should return ticket when all validations pass`() {
        // arrange
        val request = TicketRequest(licensePlate = "ABC-123", spaceId = 1L)
        val updatedSpace = ParkingSpace(id = 1L, spaceCode = "SPACE-1", status = "OCCUPIED")
        val savedTicket = Ticket(id = 1L, licensePlate = "ABC-123", parkingSpace = updatedSpace)
        `when`(parkingSpaceRepository.findById(1L)).thenReturn(Optional.of(availableSpace))
        `when`(parkingSpaceRepository.countByStatus("OCCUPIED")).thenReturn(3L)
        `when`(parkingSpaceRepository.save(any(ParkingSpace::class.java))).thenReturn(updatedSpace)
        `when`(ticketRepository.save(any(Ticket::class.java))).thenReturn(savedTicket)
        // act
        val result = parkingService.registerEntry(request)
        // assert
        assertEquals(1L, result.id)
        assertEquals("ABC-123", result.licensePlate)
        assertEquals("OCCUPIED", result.parkingSpace.status)
    }

    @Test
    fun `registerExit should throw TicketNotFoundException when ticket does not exist`() {
        // arrange
        `when`(ticketRepository.findById(99L)).thenReturn(Optional.empty())
        // act & assert
        assertThrows<TicketNotFoundException> { parkingService.registerExit(99L) }
    }

    @Test
    fun `registerExit should throw TicketAlreadyClosedException when ticket is already closed`() {
        // arrange
        val closedTicket = Ticket(id = 1L, licensePlate = "ABC-123",
            exitTime = LocalDateTime.now().minusHours(1), parkingSpace = occupiedSpace)
        `when`(ticketRepository.findById(1L)).thenReturn(Optional.of(closedTicket))
        // act & assert
        assertThrows<TicketAlreadyClosedException> { parkingService.registerExit(1L) }
    }

    @Test
    fun `registerExit should return closed ticket when ticket is open`() {
        // arrange
        val openTicket = Ticket(id = 1L, licensePlate = "ABC-123",
            entryTime = LocalDateTime.now().minusHours(2), exitTime = null, parkingSpace = occupiedSpace)
        val updatedSpace = ParkingSpace(id = 1L, spaceCode = "SPACE-1", status = "AVAILABLE")
        val closedTicket = Ticket(id = 1L, licensePlate = "ABC-123",
            entryTime = openTicket.entryTime, exitTime = LocalDateTime.now(), parkingSpace = updatedSpace)
        `when`(ticketRepository.findById(1L)).thenReturn(Optional.of(openTicket))
        `when`(parkingSpaceRepository.save(any(ParkingSpace::class.java))).thenReturn(updatedSpace)
        `when`(ticketRepository.save(any(Ticket::class.java))).thenReturn(closedTicket)
        // act
        val result = parkingService.registerExit(1L)
        // assert
        assertEquals("AVAILABLE", result.parkingSpace.status)
        assertEquals(false, result.exitTime == null)
    }
}
