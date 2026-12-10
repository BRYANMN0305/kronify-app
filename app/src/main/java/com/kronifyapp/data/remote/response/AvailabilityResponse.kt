package com.kronifyapp.data.remote.response

data class DayAvailabilityResponse(
    val date: String? = null,
    val serviceId: Long? = null,
    val serviceDurationMinutes: Int? = null,
    val slots: List<TimeSlotResponse> = emptyList(),
)

data class TimeSlotResponse(
    val employeeId: Long? = null,
    val employeeName: String? = null,
    val startAt: String? = null,
    val endAt: String? = null,
)
