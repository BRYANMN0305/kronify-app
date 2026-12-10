package com.kronifyapp.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kronifyapp.domain.model.BusinessAppointment
import com.kronifyapp.ui.components.AuroraBackground
import com.kronifyapp.ui.theme.Neon
import com.kronifyapp.ui.theme.StrokeSubtle
import com.kronifyapp.ui.theme.TextPrimary
import com.kronifyapp.ui.theme.TextSecondary
import com.kronifyapp.ui.theme.TextTertiary
import com.kronifyapp.ui.state.UserRole
import com.kronifyapp.ui.viewModel.CalendarViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.kronifyapp.domain.model.ClientAppointment

private val calendarSurface = Color(0xFF0E2025)
private val calendarHeader = Color(0xFF1D3C46)

@Composable
fun CalendarScreen(
    role: UserRole = UserRole.OWNER,
    viewModel: CalendarViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val locale = Locale("es", "CO")
    val isClient = role == UserRole.CLIENT
    LaunchedEffect(role) { viewModel.configureRole(role) }
    val filtered = state.appointments
    val days = calendarDays(state.month)
    val clientMonthAppointments = state.clientAppointments
    val visibleClientAppointments = clientMonthAppointments.filter { it.startAt.startsWith("${state.month.year}-${state.month.monthValue.toString().padStart(2, '0')}") }
    val noAppointments = if (isClient) visibleClientAppointments.isEmpty() else filtered.isEmpty()
    val selectedDayKey = state.selectedDate.toString()
    val dayBusinessAppointments = if (isClient) emptyList() else filtered.filter { it.startAt.startsWith(selectedDayKey) }.sortedBy { it.startAt }
    val dayClientAppointments = if (isClient) clientMonthAppointments.filter { it.startAt.startsWith(selectedDayKey) }.sortedBy { it.startAt } else emptyList()

    AuroraBackground {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 92.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(
                        if (isClient) "TU CALENDARIO" else "CALENDARIO OPERATIVO",
                        color = Neon,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp,
                    )
                    Text("Calendario", color = TextPrimary, fontSize = 27.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 5.dp))
                }
            }

            Row(Modifier.fillMaxWidth().padding(top = 17.dp, bottom = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MonthButton("‹") { viewModel.moveMonth(-1) }
                    Text(state.month.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)).replaceFirstChar { it.titlecase(locale) }, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp))
                    MonthButton("›") { viewModel.moveMonth(1) }
                }
            }

            if (!isClient) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterMenu(state.selectedEmployee, listOf("Todos los empleados") + state.employees.filter { it.active }.map { it.fullName }, viewModel::selectEmployee)
                    FilterMenu(state.selectedService, listOf("Todos los servicios") + state.services.filter { it.active }.map { it.name }, viewModel::selectService)
                    FilterMenu(state.selectedStatus, listOf("Todos los estados", "PENDING", "CONFIRMED", "CANCELLED", "COMPLETED"), viewModel::selectStatus)
                }
            }

            if (noAppointments && !state.isLoading && state.error == null) {
                Text(
                    if (isClient) "No tienes citas agendadas este mes."
                    else "No hay citas en este rango. Prueba cambiando de mes o quitando filtros.",
                    color = TextTertiary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 13.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF102329)).border(1.dp, StrokeSubtle, RoundedCornerShape(10.dp)).padding(horizontal = 13.dp, vertical = 12.dp))
            } else Spacer(Modifier.height(13.dp))

            if (state.error != null && !state.isLoading) {
                Text(state.error.orEmpty(), color = TextTertiary, fontSize = 12.sp, lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF102329)).border(1.dp, StrokeSubtle, RoundedCornerShape(10.dp)).padding(12.dp))
            }
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Neon) }
                else -> MonthlyGrid(
                    month = state.month,
                    days = days,
                    appointments = filtered,
                    clientAppointments = visibleClientAppointments,
                    isClient = isClient,
                    onBusinessAppointment = viewModel::selectAppointment,
                    onClientAppointment = viewModel::selectClientAppointment,
                    onDateClick = viewModel::selectDate,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
    if (state.showDayDialog) {
        DayAppointmentsDialog(
            date = state.selectedDate,
            isClient = isClient,
            businessAppointments = dayBusinessAppointments,
            clientAppointments = dayClientAppointments,
            onDismiss = viewModel::dismissDayDialog,
            onShiftDay = viewModel::shiftSelectedDay,
            onBusinessAppointment = viewModel::selectAppointment,
            onClientAppointment = viewModel::selectClientAppointment,
        )
    }
    state.selectedAppointment?.let { appointment ->
        BusinessAppointmentDialog(
            appointment = appointment,
            state = state,
            onDismiss = viewModel::dismissAppointment,
            onStatus = { status -> viewModel.updateStatus(appointment, status) },
            onLoadSlots = { date -> viewModel.loadSlots(appointment, date) },
            onReschedule = { startAt -> viewModel.rescheduleBusiness(appointment, startAt) },
            onClearError = viewModel::clearError,
        )
    }
    state.selectedClientAppointment?.let { appointment ->
        ClientAppointmentDialog(
            appointment = appointment,
            state = state,
            onDismiss = viewModel::dismissAppointment,
            onCancel = { viewModel.cancelClient(appointment) },
            onLoadSlots = { date -> viewModel.loadClientSlots(appointment, date) },
            onReschedule = { startAt -> viewModel.rescheduleClient(appointment, startAt) },
        )
    }
}

@Composable
private fun MonthButton(label: String, onClick: () -> Unit) {
    Box(Modifier.size(36.dp).clip(RoundedCornerShape(9.dp)).background(calendarHeader).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, color = Color(0xFFB9E7F0), fontSize = 21.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FilterMenu(selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(9.dp)).background(Color(0xFF416A78)).clickable { expanded = true }.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(selected, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            Text("⌄", color = TextSecondary, fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(Color(0xFF18333B))) {
            options.distinct().forEach { option ->
                DropdownMenuItem(text = { Text(option, color = TextPrimary, fontSize = 13.sp) }, onClick = { onSelect(option); expanded = false })
            }
        }
    }
}

@Composable
private fun MonthlyGrid(month: LocalDate, days: List<LocalDate?>, appointments: List<BusinessAppointment>, clientAppointments: List<ClientAppointment>, isClient: Boolean, onBusinessAppointment: (BusinessAppointment) -> Unit, onClientAppointment: (ClientAppointment) -> Unit, onDateClick: (LocalDate) -> Unit, modifier: Modifier = Modifier) {
    val weekdays = listOf("LUN", "MAR", "MIÉ", "JUE", "VIE", "SÁB", "DOM")
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(calendarSurface).border(1.dp, StrokeSubtle, RoundedCornerShape(12.dp))) {
        Row(Modifier.fillMaxWidth().height(54.dp).background(calendarHeader)) {
            weekdays.forEach { day -> Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) { Text(day, color = Color(0xFFC5F3FF), fontSize = 10.sp, fontWeight = FontWeight.Bold) } }
        }
        days.chunked(7).forEachIndexed { weekIndex, week ->
            Row(Modifier.fillMaxWidth().weight(1f)) {
                week.forEachIndexed { columnIndex, date ->
                    val dateAppointments = date?.let { day -> appointments.filter { it.startAt.startsWith(day.toString()) } }.orEmpty()
                    val dateClientAppointments = date?.let { day -> clientAppointments.filter { it.startAt.startsWith(day.toString()) } }.orEmpty()
                    Column(Modifier.weight(1f).fillMaxSize().background(if ((weekIndex + columnIndex) % 2 == 0) calendarSurface else Color(0xFF10252B)).border(.5.dp, StrokeSubtle).clickable { date?.let(onDateClick) }.padding(6.dp)) {
                        if (date != null) {
                            Text(date.dayOfMonth.toString(), color = if (date.month == month.month) Color(0xFFC5E0E7) else Color(0xFF527C87), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            if (isClient) dateClientAppointments.take(2).forEach { appointment ->
                                Text("${time(appointment.startAt)} ${appointment.serviceName}", color = Color(0xFFB9F1FF), fontSize = 8.sp, maxLines = 1,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF205061)).clickable { onClientAppointment(appointment) }.padding(horizontal = 4.dp, vertical = 3.dp))
                            } else dateAppointments.take(2).forEach { appointment ->
                                Text("${time(appointment.startAt)} ${appointment.customerName}", color = Color(0xFFB9F1FF), fontSize = 8.sp, maxLines = 1,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF205061)).clickable { onBusinessAppointment(appointment) }.padding(horizontal = 4.dp, vertical = 3.dp))
                            }
                            val extra = if (isClient) dateClientAppointments.size else dateAppointments.size
                            if (extra > 2) Text("+${extra - 2} más", color = TextTertiary, fontSize = 8.sp, modifier = Modifier.padding(top = 3.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayAppointmentsDialog(
    date: LocalDate,
    isClient: Boolean,
    businessAppointments: List<BusinessAppointment>,
    clientAppointments: List<ClientAppointment>,
    onDismiss: () -> Unit,
    onShiftDay: (Long) -> Unit,
    onBusinessAppointment: (BusinessAppointment) -> Unit,
    onClientAppointment: (ClientAppointment) -> Unit,
) {
    val locale = Locale("es", "CO")
    val dateLabel = date.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", locale))
        .replaceFirstChar { it.titlecase(locale) }
    val total = businessAppointments.size + clientAppointments.size
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF10252C),
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Column {
                Text(
                    if (isClient) "TUS CITAS" else "CITAS DEL DÍA",
                    color = Neon,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                )
                Text(dateLabel, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
                Text(
                    "$total ${if (total == 1) "cita" else "citas"}",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        },
        text = {
            if (total == 0) {
                Text(
                    if (isClient) "No tienes citas para este día." else "No hay citas para este día.",
                    color = TextTertiary,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF102329)).border(1.dp, StrokeSubtle, RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 15.dp),
                )
            } else {
                Column(
                    Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    businessAppointments.forEach { appointment ->
                        DayAppointmentRow(
                            time = time(appointment.startAt),
                            title = appointment.customerName,
                            subtitle = "${appointment.serviceName} · ${appointment.employeeName}",
                            status = appointment.status,
                            onClick = { onBusinessAppointment(appointment) },
                        )
                    }
                    clientAppointments.forEach { appointment ->
                        DayAppointmentRow(
                            time = time(appointment.startAt),
                            title = appointment.serviceName,
                            subtitle = "${appointment.employeeName} · ${appointment.serviceDurationMinutes} min",
                            status = appointment.status,
                            onClick = { onClientAppointment(appointment) },
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar", color = TextSecondary) } },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { onShiftDay(-1) }) { Text("‹ Día anterior", color = Neon) }
                TextButton(onClick = { onShiftDay(1) }) { Text("Día siguiente ›", color = Neon) }
            }
        },
    )
}

@Composable
private fun DayAppointmentRow(
    time: String,
    title: String,
    subtitle: String,
    status: String,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF143039))
            .border(1.dp, StrokeSubtle, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(time, color = Neon, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(subtitle, color = TextSecondary, fontSize = 11.sp, maxLines = 1, modifier = Modifier.padding(top = 3.dp))
        }
        Text(
            appointmentStatusLabel(status),
            color = appointmentStatusColor(status),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFF102329)).padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

private fun appointmentStatusLabel(status: String): String = when (status.uppercase()) {
    "PENDING" -> "Pendiente"
    "CONFIRMED" -> "Confirmada"
    "COMPLETED" -> "Completada"
    "CANCELLED" -> "Cancelada"
    "NO_SHOW" -> "No asistió"
    else -> status.lowercase().replaceFirstChar { it.titlecase(Locale("es", "CO")) }
}

private fun appointmentStatusColor(status: String): Color = when (status.uppercase()) {
    "CONFIRMED", "COMPLETED" -> Color(0xFF63E6B6)
    "CANCELLED", "NO_SHOW" -> Color(0xFFFF8A8A)
    else -> Color(0xFFE7B96F)
}

private fun calendarDays(month: LocalDate): List<LocalDate?> {
    val first = month.withDayOfMonth(1)
    val mondayOffset = first.dayOfWeek.value - 1
    val cells = ((mondayOffset + month.lengthOfMonth() + 6) / 7) * 7
    val gridStart = first.minusDays(mondayOffset.toLong())
    return (0 until cells).map { index -> gridStart.plusDays(index.toLong()) }
}

private fun time(value: String): String = value.substringAfter('T', "--:--").take(5)

@Composable
private fun BusinessAppointmentDialog(
    appointment: BusinessAppointment,
    state: com.kronifyapp.ui.state.CalendarUiState,
    onDismiss: () -> Unit,
    onStatus: (String) -> Unit,
    onLoadSlots: (String) -> Unit,
    onReschedule: (String) -> Unit,
    onClearError: () -> Unit,
) {
    var date by remember(appointment.appointmentId) { mutableStateOf(appointment.startAt.take(10)) }
    var picked by remember(appointment.appointmentId) { mutableStateOf("") }
    val pending = appointment.status.equals("PENDING", true)
    val confirmed = appointment.status.equals("CONFIRMED", true)
    val inPast = runCatching {
        val local = appointment.startAt.take(19).replace('T', ' ')
        java.time.LocalDateTime.parse(local, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            .isBefore(java.time.LocalDateTime.now())
    }.getOrDefault(false)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF10252C),
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Detalle de la cita") },
        text = {
            Column(Modifier.height(440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Cliente: ${appointment.customerName}")
                Text("Servicio: ${appointment.serviceName}")
                Text("Profesional: ${appointment.employeeName}")
                Text("Fecha: ${appointment.startAt.replace('T', ' ')}")
                Text("Estado: ${appointment.status}")
                appointment.customerPhone?.let { Text("Teléfono: $it") }
                appointment.customerEmail?.let { Text("Correo: $it") }
                if (state.error != null) Text(state.error, color = Color(0xFFFF9DA5))
                if ((pending || confirmed) && appointment.serviceId > 0L) {
                    Text("Reprogramar cita", color = Neon, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = date, onValueChange = { date = it; picked = ""; onClearError() }, label = { Text("Nueva fecha (AAAA-MM-DD)") }, singleLine = true)
                    OutlinedButton(onClick = { onLoadSlots(date) }, enabled = !state.slotsLoading) { Text(if (state.slotsLoading) "Consultando…" else "Buscar horarios disponibles") }
                    state.slots.forEach { slot ->
                        val start = slot.startAt.orEmpty()
                        TextButton(onClick = { picked = start }) { Text((if (picked == start) "✓ " else "") + start.replace('T', ' '), color = if (picked == start) Neon else TextPrimary) }
                    }
                    if (picked.isNotBlank()) Button(onClick = { onReschedule(picked) }, enabled = !state.actionBusy) { Text("Reprogramar") }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (pending && !inPast) TextButton(onClick = { onStatus("CONFIRMED") }, enabled = !state.actionBusy) { Text("Confirmar", color = Neon) }
                if (confirmed || (pending && inPast)) TextButton(onClick = { onStatus("COMPLETED") }, enabled = !state.actionBusy) { Text("Completar", color = Neon) }
                if (confirmed || (pending && inPast)) TextButton(onClick = { onStatus("NO_SHOW") }, enabled = !state.actionBusy && runCatching {
                        val local = appointment.endAt.take(19).replace('T', ' ')
                        java.time.LocalDateTime.parse(local, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).isBefore(java.time.LocalDateTime.now())
                    }.getOrDefault(false)) { Text("No asistió", color = Neon) }
            }
        },
        dismissButton = {
            Row {
                if (pending || confirmed) TextButton(onClick = { onStatus("CANCELLED") }, enabled = !state.actionBusy) { Text("Cancelar", color = Color(0xFFFF9DA5)) }
                TextButton(onClick = onDismiss) { Text("Cerrar", color = TextSecondary) }
            }
        },
    )
}

@Composable
private fun ClientAppointmentDialog(
    appointment: ClientAppointment,
    state: com.kronifyapp.ui.state.CalendarUiState,
    onDismiss: () -> Unit,
    onCancel: () -> Unit,
    onLoadSlots: (String) -> Unit,
    onReschedule: (String) -> Unit,
) {
    var date by remember(appointment.appointmentId) { mutableStateOf(appointment.startAt.take(10)) }
    var picked by remember(appointment.appointmentId) { mutableStateOf("") }
    val canManage = appointment.status == "PENDING" || appointment.status == "CONFIRMED"
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF10252C),
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("${appointment.serviceName} · Tu cita") },
        text = {
            Column(Modifier.height(440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Profesional: ${appointment.employeeName}")
                Text("Fecha: ${appointment.startAt.replace('T', ' ')}")
                Text("Duración: ${appointment.serviceDurationMinutes} min")
                Text("Estado: ${appointment.status}")
                if (appointment.customerPhone != null) Text("Teléfono: ${appointment.customerPhone}")
                if (appointment.customerEmail != null) Text("Correo: ${appointment.customerEmail}")
                if (state.error != null) Text(state.error, color = Color(0xFFFF9DA5))
                if (canManage) {
                    Text("Reprogramar cita", color = Neon, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = date, onValueChange = { date = it; picked = "" }, label = { Text("Nueva fecha (AAAA-MM-DD)") }, singleLine = true)
                    OutlinedButton(onClick = { onLoadSlots(date) }, enabled = !state.slotsLoading) { Text(if (state.slotsLoading) "Consultando…" else "Buscar horarios disponibles") }
                    state.slots.forEach { slot ->
                        val start = slot.startAt.orEmpty()
                        TextButton(onClick = { picked = start }) { Text((if (picked == start) "✓ " else "") + start.replace('T', ' '), color = if (picked == start) Neon else TextPrimary) }
                    }
                    if (picked.isNotBlank()) Button(onClick = { onReschedule(picked) }, enabled = !state.actionBusy) { Text("Reprogramar cita") }
                    Text("Una vez cancelada no podrás revertir la acción.", color = TextTertiary, fontSize = 12.sp)
                } else Text("Esta cita ya no se puede modificar.")
            }
        },
        confirmButton = { if (canManage) TextButton(onClick = onCancel, enabled = !state.actionBusy) { Text("Cancelar cita", color = Color(0xFFFF9DA5)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cerrar", color = TextSecondary) } },
    )
}
