package com.kronifyapp.data.mapper.response

import com.kronifyapp.data.remote.response.AppointmentResponse
import com.kronifyapp.domain.model.BusinessAppointment

fun AppointmentResponse.toDomain() = BusinessAppointment(
    appointmentId = appointmentId,
    businessId = businessId,
    serviceId = serviceId,
    serviceName = serviceName,
    serviceDurationMinutes = serviceDurationMinutes,
    employeeId = employeeId,
    employeeName = employeeName,
    customerName = customerName.orEmpty().ifBlank { "Cliente" },
    customerPhone = customerPhone,
    customerEmail = customerEmail,
    startAt = startAt,
    endAt = endAt,
    status = status,
    origin = origin,
    createdAt = createdAt.orEmpty(),
)
