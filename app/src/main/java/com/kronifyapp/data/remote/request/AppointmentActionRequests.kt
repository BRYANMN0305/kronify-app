package com.kronifyapp.data.remote.request

data class AppointmentStatusUpdateRequest(
    val status: String,
    val cancellationReason: String? = null,
)

data class AppointmentRescheduleRequest(val startAt: String)

data class AppointmentCreateRequest(
    val businessId: Long,
    val serviceId: Long,
    val employeeId: Long,
    val startAt: String,
    val customerName: String? = null,
    val customerPhone: String? = null,
    val customerEmail: String? = null,
)
