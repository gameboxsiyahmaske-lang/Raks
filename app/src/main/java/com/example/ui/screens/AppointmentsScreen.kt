package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.ReminderOption
import com.example.data.remote.AppointmentModel
import com.example.data.remote.StaffModel
import com.example.reminder.ReminderScheduler
import com.example.ui.components.RaksCard
import com.example.ui.components.RaksOptionChip
import com.example.ui.components.RaksSecondaryButton
import com.example.ui.components.RaksTopHeader
import com.example.ui.components.StaffAvatar
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DisabledBorder
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SoftGoldSurface
import com.example.ui.theme.SoftGreenSurface
import com.example.ui.theme.SoftRedSurface
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCard
import com.example.ui.viewmodel.AppointmentsFilter
import com.example.ui.viewmodel.UiState
import com.example.util.DateTimeUtils

@Composable
fun AppointmentsScreen(
    appointmentsUiState: UiState<List<AppointmentModel>>,
    filteredAppointments: List<AppointmentModel>,
    staffList: List<StaffModel>,
    remindersMap: Map<String, Int>,
    selectedFilter: AppointmentsFilter,
    searchQuery: String,
    canCancelAppointment: (AppointmentModel) -> Boolean,
    onFilterChange: (AppointmentsFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onCancelAppointment: (AppointmentModel) -> Unit,
    onUpdateReminder: (AppointmentModel, ReminderOption) -> Unit,
    onRebook: (AppointmentModel) -> Unit,
    onOpenShopInfo: () -> Unit
) {
    val context = LocalContext.current
    var pendingConfirmCancelId by remember { mutableStateOf<String?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { _ -> }
    )

    Column(modifier = Modifier.fillMaxSize()) {
        RaksTopHeader(
            title = "Dolu Randevular",
            onInfoClick = onOpenShopInfo
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Ad soyad, berber veya hizmet ara...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Ara",
                        tint = MutedTaupe
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EspressoInk,
                    unfocusedBorderColor = WarmBorder,
                    focusedContainerColor = WarmCard,
                    unfocusedContainerColor = WarmCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("appointments_search_input")
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppointmentsFilter.entries.forEach { filter ->
                    RaksOptionChip(
                        label = filter.label,
                        selected = selectedFilter == filter,
                        onClick = { onFilterChange(filter) },
                        testTag = "filter_${filter.name}"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (appointmentsUiState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BrassGold)
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    RaksCard(borderColor = CrimsonRed) {
                        Text(
                            text = "Randevular yüklenemedi",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrimsonRed
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = appointmentsUiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedTaupe
                        )
                    }
                }
            }

            is UiState.Success -> {
                if (filteredAppointments.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EventAvailable,
                                contentDescription = "Randevu yok",
                                tint = BrassGold,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Henüz kayıtlı randevu yok",
                                style = MaterialTheme.typography.titleMedium,
                                color = EspressoInk
                            )
                            Text(
                                text = "Randevu sekmesinden ad ve soyadınızı girerek randevu oluşturduğunuzda tüm cihazlarda isimlerle birlikte görünür.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedTaupe
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredAppointments, key = { it.id }) { appt ->
                            val isCancelled = appt.status == AppointmentModel.STATUS_CANCELLED
                            val staffObj = staffList.firstOrNull { it.id == appt.staffId }
                            val withinOneHour = DateTimeUtils.isWithinOneHour(appt.startEpochMillis)
                            val isPast = appt.startEpochMillis <= System.currentTimeMillis()
                            val isConfirmingCancel = pendingConfirmCancelId == appt.id
                            val canCancel = canCancelAppointment(appt)
                            val reminderMinutes = remindersMap[appt.id]

                            var reminderMenuExpanded by remember { mutableStateOf(false) }

                            RaksCard(
                                modifier = Modifier
                                    .alpha(if (isCancelled) 0.78f else 1f)
                                    .testTag("appointment_card_${appt.id}"),
                                borderColor = if (isConfirmingCancel) CrimsonRed else WarmBorder
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${DateTimeUtils.formatDisplayDay(appt.dateIso)} · ${appt.timeSlot}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EspressoInk
                                    )
                                    val (statusText, statusBg, statusFg) = when {
                                        isCancelled -> Triple("İptal edildi", SoftRedSurface, CrimsonRed)
                                        isPast -> Triple("Tamamlandı", SoftGoldSurface, BrassGold)
                                        else -> Triple("Onaylandı", SoftGreenSurface, PineGreen)
                                    }
                                    Surface(
                                        color = statusBg,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = statusFg,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = "Müşteri adı",
                                        tint = BrassGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = appt.customerName,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = EspressoInk
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StaffAvatar(
                                        name = appt.staffName,
                                        photoBase64 = staffObj?.photoBase64,
                                        size = 26.dp
                                    )
                                    Text(
                                        text = "${appt.serviceName} · ${appt.staffName} · ${appt.priceTl} ₺ (Nakit)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedTaupe
                                    )
                                }

                                if (appt.hairStyle != "—" || appt.beardStyle != "—") {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = listOf(appt.hairStyle, appt.beardStyle)
                                            .filter { it != "—" }
                                            .joinToString(" · "),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MutedTaupe
                                    )
                                }

                                if (!appt.note.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Not: ${appt.note}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EspressoInk
                                    )
                                }

                                if (!isCancelled && !isPast) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        color = WarmBorder
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box {
                                            val reminderOpt = ReminderOption.fromMinutes(reminderMinutes)
                                            Surface(
                                                onClick = { reminderMenuExpanded = true },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (reminderMinutes != null) SoftGoldSurface else Color.Transparent,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (reminderMinutes != null) BrassGold else WarmBorder
                                                ),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("reminder_button_${appt.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (reminderMinutes != null) {
                                                            Icons.Outlined.NotificationsActive
                                                        } else {
                                                            Icons.Outlined.NotificationsOff
                                                        },
                                                        contentDescription = "Hatırlatıcı",
                                                        tint = if (reminderMinutes != null) BrassGold else MutedTaupe,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = if (reminderMinutes != null) {
                                                            "Hatırlatıcı: ${reminderOpt.label}"
                                                        } else {
                                                            "Hatırlatıcı Ekle"
                                                        },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = EspressoInk
                                                    )
                                                }
                                            }

                                            DropdownMenu(
                                                expanded = reminderMenuExpanded,
                                                onDismissRequest = { reminderMenuExpanded = false }
                                            ) {
                                                ReminderOption.entries.forEach { opt ->
                                                    DropdownMenuItem(
                                                        text = { Text(opt.label) },
                                                        onClick = {
                                                            reminderMenuExpanded = false
                                                            if (opt != ReminderOption.NONE &&
                                                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                                            ) {
                                                                val granted = ContextCompat.checkSelfPermission(
                                                                    context,
                                                                    Manifest.permission.POST_NOTIFICATIONS
                                                                ) == PackageManager.PERMISSION_GRANTED
                                                                if (!granted) {
                                                                    notificationPermissionLauncher.launch(
                                                                        Manifest.permission.POST_NOTIFICATIONS
                                                                    )
                                                                }
                                                            }
                                                            onUpdateReminder(appt, opt)
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        IconButton(
                                            onClick = {
                                                val intent = ReminderScheduler.buildCalendarInsertIntent(appt)
                                                runCatching { context.startActivity(intent) }
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("calendar_export_${appt.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CalendarMonth,
                                                contentDescription = "Takvime Ekle",
                                                tint = BrassGold
                                            )
                                        }
                                    }

                                    if (canCancel) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        if (withinOneHour) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                RaksSecondaryButton(
                                                    text = "İptal edilemez",
                                                    onClick = {},
                                                    enabled = false,
                                                    borderColor = DisabledBorder,
                                                    textColor = MutedTaupe
                                                )
                                                Text(
                                                    text = "1 saatten az kaldı.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MutedTaupe
                                                )
                                            }
                                        } else if (isConfirmingCancel) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = "Randevu iptal edilsin mi?",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.Medium
                                                    ),
                                                    color = EspressoInk
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    RaksSecondaryButton(
                                                        text = "Vazgeç",
                                                        onClick = { pendingConfirmCancelId = null },
                                                        modifier = Modifier.weight(1f),
                                                        testTag = "cancel_abort_${appt.id}"
                                                    )
                                                    Button(
                                                        onClick = {
                                                            pendingConfirmCancelId = null
                                                            onCancelAppointment(appt)
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = CrimsonRed,
                                                            contentColor = Color.White
                                                        ),
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 48.dp)
                                                            .testTag("cancel_confirm_${appt.id}")
                                                    ) {
                                                        Text("İptal et")
                                                    }
                                                }
                                            }
                                        } else {
                                            RaksSecondaryButton(
                                                text = "Randevuyu iptal et",
                                                onClick = { pendingConfirmCancelId = appt.id },
                                                borderColor = CrimsonRed,
                                                textColor = CrimsonRed,
                                                modifier = Modifier.fillMaxWidth(),
                                                testTag = "cancel_request_${appt.id}"
                                            )
                                        }
                                    }
                                } else if (isCancelled || isPast) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    RaksSecondaryButton(
                                        text = "Tekrar Randevu Al",
                                        onClick = { onRebook(appt) },
                                        borderColor = EspressoInk,
                                        textColor = EspressoInk,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "rebook_${appt.id}"
                                    )
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}
