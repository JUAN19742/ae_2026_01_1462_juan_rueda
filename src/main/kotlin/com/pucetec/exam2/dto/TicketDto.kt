package com.pucetec.exam2.dto

data class TicketRequest(
    val licensePlate: String,
    val spaceId: Long,
)

data class TicketResponse(
    val id: Long,
    val licensePlate: String,
    val entryTime: String,
    val exitTime: String?,
    val parkingSpace: ParkingSpaceResponse,
)
