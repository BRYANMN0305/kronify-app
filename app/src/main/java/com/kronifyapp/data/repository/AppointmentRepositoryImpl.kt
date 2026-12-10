package com.kronifyapp.data.repository

import com.kronifyapp.data.mapper.response.toDomain
import com.kronifyapp.data.remote.AppointmentApi
import com.kronifyapp.domain.model.BusinessAppointment
import com.kronifyapp.domain.model.ClientAppointment
import com.kronifyapp.domain.model.RecentBusiness
import com.kronifyapp.domain.repository.AppointmentRepository
import javax.inject.Inject
import com.kronifyapp.data.remote.request.AppointmentStatusUpdateRequest
import com.kronifyapp.data.remote.request.AppointmentRescheduleRequest
import com.kronifyapp.data.remote.request.AppointmentCreateRequest
import com.kronifyapp.data.remote.response.TimeSlotResponse

class AppointmentRepositoryImpl @Inject constructor(
    private val appointmentApi: AppointmentApi,
) : AppointmentRepository {
    override suspend fun getClientHistory(token: String): List<ClientAppointment> =
        appointmentApi.getClientHistory("Bearer $token", page = 0, size = 200, sort = listOf("startAt,asc")).content.map { response ->
            ClientAppointment(
                appointmentId = response.appointmentId,
                businessId = response.businessId.takeIf { it > 0L },
                serviceId = response.serviceId.takeIf { it > 0L },
                serviceName = response.serviceName.ifBlank { "Servicio" },
                serviceDurationMinutes = response.serviceDurationMinutes,
                employeeId = response.employeeId.takeIf { it > 0L },
                employeeName = response.employeeName.ifBlank { "Profesional" },
                startAt = response.startAt,
                endAt = response.endAt,
                status = response.status.ifBlank { "PENDING" },
                customerName = response.customerName,
                customerPhone = response.customerPhone,
                customerEmail = response.customerEmail,
                origin = response.origin,
            )
        }

    override suspend fun getRecentBusinesses(token: String): List<RecentBusiness> =
        appointmentApi.getRecentBusinesses("Bearer $token")
            .filter { it.businessId > 0L && it.name.isNotBlank() }
            .map { response ->
                RecentBusiness(
                    businessId = response.businessId,
                    name = response.name,
                    slug = response.slug,
                    logoUrl = response.logoUrl,
                    category = response.category,
                    address = response.address,
                    lastAppointmentAt = response.lastAppointmentAt,
                )
            }

    override suspend fun getAgenda(
        token: String,
        startDate: String,
        endDate: String,
        employeeId: Long?, serviceId: Long?, status: String?,
    ): List<BusinessAppointment> = appointmentApi.getAgenda("Bearer $token", startDate, endDate, employeeId, serviceId, status).map { it.toDomain() }

    override suspend fun updateStatus(token: String, appointmentId: Long, status: String): BusinessAppointment =
        appointmentApi.updateStatus("Bearer $token", appointmentId, AppointmentStatusUpdateRequest(status)).toDomain()

    override suspend fun rescheduleBusinessAppointment(token: String, appointmentId: Long, startAt: String): BusinessAppointment =
        appointmentApi.rescheduleBusinessAppointment("Bearer $token", appointmentId, AppointmentRescheduleRequest(startAt)).toDomain()

    override suspend fun cancelClientAppointment(token: String, appointmentId: Long): ClientAppointment =
        appointmentApi.cancelClientAppointment("Bearer $token", appointmentId).toClientDomain()

    override suspend fun rescheduleClientAppointment(token: String, appointment: ClientAppointment, startAt: String): ClientAppointment {
        val businessId = appointment.businessId ?: error("La cita no tiene negocio asociado.")
        val serviceId = appointment.serviceId ?: error("La cita no tiene servicio asociado.")
        val employeeId = appointment.employeeId ?: error("La cita no tiene profesional asociado.")
        val created = appointmentApi.createClientAppointment(
            "Bearer $token",
            AppointmentCreateRequest(businessId, serviceId, employeeId, startAt, appointment.customerName, appointment.customerPhone, appointment.customerEmail),
        )
        try {
            appointmentApi.cancelClientAppointment("Bearer $token", appointment.appointmentId)
        } catch (error: Throwable) {
            created.appointmentId.takeIf { it > 0L }?.let { runCatching { appointmentApi.cancelClientAppointment("Bearer $token", it) } }
            throw error
        }
        return created.toClientDomain()
    }

    override suspend fun getAvailability(businessId: Long, serviceId: Long, date: String, employeeId: Long?): List<TimeSlotResponse> =
        appointmentApi.getAvailability(businessId.toString(), serviceId, date, employeeId).slots

    private fun com.kronifyapp.data.remote.response.AppointmentResponse.toClientDomain() = ClientAppointment(
        appointmentId = appointmentId, businessId = businessId.takeIf { it > 0 }, serviceId = serviceId.takeIf { it > 0 },
        serviceName = serviceName.ifBlank { "Servicio" }, serviceDurationMinutes = serviceDurationMinutes,
        employeeId = employeeId.takeIf { it > 0 }, employeeName = employeeName.ifBlank { "Profesional" },
        startAt = startAt, endAt = endAt, status = status.ifBlank { "PENDING" }, customerName = customerName,
        customerPhone = customerPhone, customerEmail = customerEmail, origin = origin,
    )
}
