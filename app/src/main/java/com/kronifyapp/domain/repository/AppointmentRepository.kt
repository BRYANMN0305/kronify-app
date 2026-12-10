package com.kronifyapp.domain.repository

import com.kronifyapp.domain.model.BusinessAppointment
import com.kronifyapp.domain.model.ClientAppointment
import com.kronifyapp.domain.model.RecentBusiness
import com.kronifyapp.data.remote.response.TimeSlotResponse

interface AppointmentRepository {
    suspend fun getAgenda(token: String, startDate: String, endDate: String, employeeId: Long? = null, serviceId: Long? = null, status: String? = null): List<BusinessAppointment>
    suspend fun getClientHistory(token: String): List<ClientAppointment>
    suspend fun getRecentBusinesses(token: String): List<RecentBusiness>
    suspend fun updateStatus(token: String, appointmentId: Long, status: String): BusinessAppointment
    suspend fun rescheduleBusinessAppointment(token: String, appointmentId: Long, startAt: String): BusinessAppointment
    suspend fun cancelClientAppointment(token: String, appointmentId: Long): ClientAppointment
    suspend fun rescheduleClientAppointment(token: String, appointment: ClientAppointment, startAt: String): ClientAppointment
    suspend fun getAvailability(businessId: Long, serviceId: Long, date: String, employeeId: Long?): List<TimeSlotResponse>
}
