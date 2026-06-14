package com.minidu03.unihub.data.model

data class Ride(
    val id: String = "",
    val driverId: String = "",
    val driverName: String = "",
    val driverUniversity: String = "",
    val driverRating: Double = 0.0,
    val pickupName: String = "",
    val dropoffName: String = "",
    val pickupLat: Double = 0.0,
    val pickupLng: Double = 0.0,
    val dropoffLat: Double = 0.0,
    val dropoffLng: Double = 0.0,
    val vehicleType: String = "",
    val vehicleNumber: String = "",
    val availableSeats: Int = 1,
    val pricePerSeat: Double = 0.0,
    val departureTime: String = "",
    val departureDate: String = "",
    val status: String = "active",
    val totalDistance: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

data class RideBooking(
    val id: String = "",
    val rideId: String = "",
    val driverName: String = "",
    val passengerId: String = "",
    val passengerName: String = "",
    val seats: Int = 1,
    val totalFare: Double = 0.0,
    val appCommission: Double = 0.0,
    val driverEarnings: Double = 0.0,
    val status: String = "pending",
    val pickupName: String = "",
    val dropoffName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)