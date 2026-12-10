package com.kronifyapp.data.remote

import com.kronifyapp.data.remote.response.AppointmentResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import com.kronifyapp.data.remote.response.PageAppointmentResponse
import com.kronifyapp.data.remote.response.RecentBusinessResponse
import com.kronifyapp.data.remote.response.DayAvailabilityResponse
import com.kronifyapp.data.remote.request.AppointmentStatusUpdateRequest
import com.kronifyapp.data.remote.request.AppointmentRescheduleRequest
import com.kronifyapp.data.remote.request.AppointmentCreateRequest
import retrofit2.http.Body
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface AppointmentApi {
    @GET("appointments/history")
    suspend fun getClientHistory(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 200,
        @Query("sort") sort: List<String> = listOf("startAt,asc"),
    ): PageAppointmentResponse

    @GET("appointments/recent-businesses")
    suspend fun getRecentBusinesses(
        @Header("Authorization") token: String,
    ): List<RecentBusinessResponse>

    @GET("business/appointments/agenda")
    suspend fun getAgenda(
        @Header("Authorization") token: String,
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("employeeId") employeeId: Long? = null,
        @Query("serviceId") serviceId: Long? = null,
        @Query("status") status: String? = null,
        @Query("origin") origin: String? = null,
    ): List<AppointmentResponse>

    @PATCH("business/appointments/{appointmentId}/status")
    suspend fun updateStatus(
        @Header("Authorization") token: String,
        @Path("appointmentId") appointmentId: Long,
        @Body request: AppointmentStatusUpdateRequest,
    ): AppointmentResponse

    @PATCH("business/appointments/{appointmentId}/reschedule")
    suspend fun rescheduleBusinessAppointment(
        @Header("Authorization") token: String,
        @Path("appointmentId") appointmentId: Long,
        @Body request: AppointmentRescheduleRequest,
    ): AppointmentResponse

    @POST("appointments/cancel/{appointmentId}")
    suspend fun cancelClientAppointment(
        @Header("Authorization") token: String,
        @Path("appointmentId") appointmentId: Long,
    ): AppointmentResponse

    @POST("appointments/")
    suspend fun createClientAppointment(
        @Header("Authorization") token: String,
        @Body request: AppointmentCreateRequest,
    ): AppointmentResponse

    @GET("public/businesses/{businessId}/availability")
    suspend fun getAvailability(
        @Path("businessId") businessId: String,
        @Query("serviceId") serviceId: Long,
        @Query("date") date: String,
        @Query("employeeId") employeeId: Long? = null,
    ): DayAvailabilityResponse
}
