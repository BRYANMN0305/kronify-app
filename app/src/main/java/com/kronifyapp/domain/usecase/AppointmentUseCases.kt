package com.kronifyapp.domain.usecase

import com.kronifyapp.domain.repository.AppointmentRepository

class GetBusinessAgendaUseCase(private val repository: AppointmentRepository) {
    suspend operator fun invoke(token: String, startDate: String, endDate: String, employeeId: Long? = null, serviceId: Long? = null, status: String? = null) =
        repository.getAgenda(token, startDate, endDate, employeeId, serviceId, status)
}

class GetClientAppointmentHistoryUseCase(private val repository: AppointmentRepository) {
    suspend operator fun invoke(token: String) = repository.getClientHistory(token)
}

class GetRecentBusinessesUseCase(private val repository: AppointmentRepository) {
    suspend operator fun invoke(token: String) = repository.getRecentBusinesses(token)
}

class UpdateAppointmentStatusUseCase(private val repository: AppointmentRepository) {
    suspend operator fun invoke(token: String, appointmentId: Long, status: String) = repository.updateStatus(token, appointmentId, status)
}

class RescheduleBusinessAppointmentUseCase(private val repository: AppointmentRepository) {
    suspend operator fun invoke(token: String, appointmentId: Long, startAt: String) = repository.rescheduleBusinessAppointment(token, appointmentId, startAt)
}

class CancelClientAppointmentUseCase(private val repository: AppointmentRepository) {
    suspend operator fun invoke(token: String, appointmentId: Long) = repository.cancelClientAppointment(token, appointmentId)
}

class RescheduleClientAppointmentUseCase(private val repository: AppointmentRepository) {
    suspend operator fun invoke(token: String, appointment: com.kronifyapp.domain.model.ClientAppointment, startAt: String) = repository.rescheduleClientAppointment(token, appointment, startAt)
}

class GetAppointmentAvailabilityUseCase(private val repository: AppointmentRepository) {
    suspend operator fun invoke(businessId: Long, serviceId: Long, date: String, employeeId: Long?) = repository.getAvailability(businessId, serviceId, date, employeeId)
}
