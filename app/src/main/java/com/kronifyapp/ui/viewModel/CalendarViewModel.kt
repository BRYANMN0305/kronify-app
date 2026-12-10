package com.kronifyapp.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kronifyapp.data.local.SessionStore
import com.kronifyapp.domain.usecase.ListEmployeesUseCase
import com.kronifyapp.domain.usecase.ListServicesUseCase
import com.kronifyapp.domain.usecase.GetBusinessAgendaUseCase
import com.kronifyapp.domain.usecase.GetClientAppointmentHistoryUseCase
import com.kronifyapp.domain.usecase.UpdateAppointmentStatusUseCase
import com.kronifyapp.domain.usecase.RescheduleBusinessAppointmentUseCase
import com.kronifyapp.domain.usecase.CancelClientAppointmentUseCase
import com.kronifyapp.domain.usecase.RescheduleClientAppointmentUseCase
import com.kronifyapp.domain.usecase.GetAppointmentAvailabilityUseCase
import com.kronifyapp.domain.model.BusinessAppointment
import com.kronifyapp.domain.model.ClientAppointment
import com.kronifyapp.data.remote.response.TimeSlotResponse
import com.kronifyapp.ui.state.CalendarUiState
import com.kronifyapp.ui.state.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val sessionStore: SessionStore,
    private val getBusinessAgendaUseCase: GetBusinessAgendaUseCase,
    private val listEmployeesUseCase: ListEmployeesUseCase,
    private val listServicesUseCase: ListServicesUseCase,
    private val getClientAppointmentHistoryUseCase: GetClientAppointmentHistoryUseCase,
    private val updateAppointmentStatusUseCase: UpdateAppointmentStatusUseCase,
    private val rescheduleBusinessAppointmentUseCase: RescheduleBusinessAppointmentUseCase,
    private val cancelClientAppointmentUseCase: CancelClientAppointmentUseCase,
    private val rescheduleClientAppointmentUseCase: RescheduleClientAppointmentUseCase,
    private val getAppointmentAvailabilityUseCase: GetAppointmentAvailabilityUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState = _uiState.asStateFlow()

    private var configuredRole: UserRole? = null

    fun configureRole(role: UserRole) {
        if (configuredRole == role) return
        configuredRole = role
        loadMonth(_uiState.value.month)
        if (role != UserRole.CLIENT) loadFilters()
    }

    private fun loadFilters() {
        val token = sessionStore.token ?: return
        viewModelScope.launch {
            val employees = runCatching { listEmployeesUseCase(token) }.getOrDefault(emptyList())
            val services = runCatching { listServicesUseCase(token) }.getOrDefault(emptyList())
            _uiState.update { it.copy(employees = employees, services = services) }
            if (configuredRole != UserRole.CLIENT) loadMonth(_uiState.value.month)
        }
    }

    fun selectEmployee(value: String) { _uiState.update { it.copy(selectedEmployee = value) }; if (configuredRole != UserRole.CLIENT) loadMonth() }
    fun selectService(value: String) { _uiState.update { it.copy(selectedService = value) }; if (configuredRole != UserRole.CLIENT) loadMonth() }
    fun selectStatus(value: String) { _uiState.update { it.copy(selectedStatus = value) }; if (configuredRole != UserRole.CLIENT) loadMonth() }
    fun selectAppointment(value: BusinessAppointment) = _uiState.update { it.copy(selectedAppointment = value, error = null) }
    fun selectClientAppointment(value: ClientAppointment) = _uiState.update { it.copy(selectedClientAppointment = value, error = null, slots = emptyList(), slotsDate = "") }
    fun dismissAppointment() = _uiState.update { it.copy(selectedAppointment = null, selectedClientAppointment = null, slots = emptyList(), slotsDate = "") }
    fun clearError() = _uiState.update { it.copy(error = null) }

    fun updateStatus(appointment: BusinessAppointment, status: String) = runAction {
        val token = requireNotNull(sessionStore.token)
        updateAppointmentStatusUseCase(token, appointment.appointmentId, status)
        dismissAppointment()
        refreshAgenda(token, _uiState.value.month)
    }

    fun rescheduleBusiness(appointment: BusinessAppointment, startAt: String) = runAction {
        val token = requireNotNull(sessionStore.token)
        rescheduleBusinessAppointmentUseCase(token, appointment.appointmentId, startAt)
        dismissAppointment()
        refreshAgenda(token, _uiState.value.month)
    }

    fun cancelClient(appointment: ClientAppointment) = runAction {
        val token = requireNotNull(sessionStore.token)
        cancelClientAppointmentUseCase(token, appointment.appointmentId)
        dismissAppointment()
        refreshClientHistory(token)
    }

    fun rescheduleClient(appointment: ClientAppointment, startAt: String) = runAction {
        val token = requireNotNull(sessionStore.token)
        rescheduleClientAppointmentUseCase(token, appointment, startAt)
        dismissAppointment()
        refreshClientHistory(token)
    }

    fun loadSlots(appointment: BusinessAppointment, date: String) {
        val businessId = sessionStore.businessId ?: appointment.businessId
        if (appointment.serviceId <= 0L || businessId <= 0L) {
            _uiState.update { it.copy(error = "La cita no tiene datos suficientes para consultar horarios.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(slotsLoading = true, slotsDate = date, slots = emptyList(), error = null) }
            runCatching { getAppointmentAvailabilityUseCase(businessId, appointment.serviceId, date, appointment.employeeId.takeIf { it > 0L }) }
                .onSuccess { slots -> _uiState.update { it.copy(slotsLoading = false, slots = slots.filter { it.startAt != appointment.startAt }) } }
                .onFailure { error -> _uiState.update { it.copy(slotsLoading = false, error = error.message ?: "No se pudieron consultar horarios disponibles.") } }
        }
    }

    fun loadClientSlots(appointment: ClientAppointment, date: String) {
        val businessId = appointment.businessId
        val serviceId = appointment.serviceId
        if (businessId == null || serviceId == null) {
            _uiState.update { it.copy(error = "La cita no tiene datos suficientes para consultar horarios.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(slotsLoading = true, slotsDate = date, slots = emptyList(), error = null) }
            runCatching { getAppointmentAvailabilityUseCase(businessId, serviceId, date, appointment.employeeId) }
                .onSuccess { slots -> _uiState.update { it.copy(slotsLoading = false, slots = slots.filter { it.startAt != appointment.startAt }) } }
                .onFailure { error -> _uiState.update { it.copy(slotsLoading = false, error = error.message ?: "No se pudieron consultar horarios disponibles.") } }
        }
    }

    private fun runAction(action: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionBusy = true, error = null) }
            runCatching { action() }.onFailure { error -> _uiState.update { it.copy(error = error.message ?: "No se pudo actualizar la cita.") } }
            _uiState.update { it.copy(actionBusy = false) }
        }
    }

    private suspend fun refreshAgenda(token: String, month: LocalDate) {
        val employeeId = _uiState.value.employees.firstOrNull { it.fullName == _uiState.value.selectedEmployee }?.employeeId
        val serviceId = _uiState.value.services.firstOrNull { it.name == _uiState.value.selectedService }?.id
        val status = _uiState.value.selectedStatus.takeUnless { it == "Todos los estados" }
        runCatching { getBusinessAgendaUseCase(token, month.withDayOfMonth(1).toString(), month.withDayOfMonth(1).plusMonths(1).minusDays(1).toString(), employeeId, serviceId, status) }
            .onSuccess { list -> _uiState.update { it.copy(appointments = list) } }
    }

    private suspend fun refreshClientHistory(token: String) {
        runCatching { getClientAppointmentHistoryUseCase(token) }
            .onSuccess { list -> _uiState.update { it.copy(clientAppointments = list) } }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date, showDayDialog = true) }
        if (date.month != _uiState.value.month.month || date.year != _uiState.value.month.year) {
            _uiState.update { it.copy(month = date.withDayOfMonth(1)) }
            loadMonth(date.withDayOfMonth(1))
        }
    }

    fun shiftSelectedDay(amount: Long) {
        selectDate(_uiState.value.selectedDate.plusDays(amount))
    }

    fun dismissDayDialog() = _uiState.update { it.copy(showDayDialog = false) }

    fun moveMonth(amount: Long) {
        val month = _uiState.value.month.plusMonths(amount).withDayOfMonth(1)
        _uiState.update { it.copy(month = month, selectedDate = month) }
        if (configuredRole == UserRole.CLIENT) {
            viewModelScope.launch { sessionStore.token?.let { refreshClientHistory(it) } }
        } else loadMonth(month)
    }

    fun loadMonth(month: LocalDate = _uiState.value.month) {
        val token = sessionStore.token
        if (token.isNullOrBlank()) {
            _uiState.update { it.copy(isLoading = false, error = "Inicia sesión para consultar la agenda.") }
            return
        }
        val start = month.withDayOfMonth(1)
        val end = start.plusMonths(1).minusDays(1)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = configuredRole != UserRole.CLIENT, error = null, month = start) }
            val role = configuredRole
            if (role == UserRole.CLIENT) {
                val history = runCatching { getClientAppointmentHistoryUseCase(token) }
                history.onSuccess { list -> _uiState.update { it.copy(isLoading = false, clientAppointments = list, appointments = emptyList()) } }
                    .onFailure { error -> _uiState.update { it.copy(isLoading = false, error = error.message ?: "No se pudo cargar tu historial.") } }
            } else {
                val employeeId = _uiState.value.employees.firstOrNull { it.fullName == _uiState.value.selectedEmployee }?.employeeId
                val serviceId = _uiState.value.services.firstOrNull { it.name == _uiState.value.selectedService }?.id
                val status = _uiState.value.selectedStatus.takeUnless { it == "Todos los estados" }
                runCatching { getBusinessAgendaUseCase(token, start.toString(), end.toString(), employeeId, serviceId, status) }
                    .onSuccess { list -> _uiState.update { it.copy(isLoading = false, appointments = list, clientAppointments = emptyList()) } }
                    .onFailure { error -> _uiState.update { it.copy(isLoading = false, error = error.message ?: "No se pudo cargar la agenda.") } }
            }
        }
    }
}
    
