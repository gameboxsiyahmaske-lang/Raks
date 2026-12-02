package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BarberCatalog
import com.example.data.remote.AppointmentModel
import com.example.data.remote.BarberBlockModel
import com.example.data.remote.StaffModel
import com.example.ui.components.RaksCard
import com.example.ui.components.RaksPrimaryButton
import com.example.ui.components.RaksSectionLabel
import com.example.ui.components.RaksTopHeader
import com.example.ui.components.StaffAvatar
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DisabledBorder
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.SandBackground
import com.example.ui.theme.SoftRedSurface
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCard
import com.example.ui.theme.WarmSurfaceAlt
import com.example.ui.viewmodel.BookingDraftState
import com.example.util.DateTimeUtils
import com.example.util.DayOption

@Composable
fun DateTimeScreen(
    draft: BookingDraftState,
    days: List<DayOption>,
    activeStaff: List<StaffModel>,
    bookedSlotsMap: Map<String, AppointmentModel>,
    blockedSlotsMap: Map<String, BarberBlockModel>,
    dayOccupiedAppointments: List<AppointmentModel>,
    isAdmin: Boolean,
    onSelectDate: (String) -> Unit,
    onSelectStaff: (String) -> Unit,
    onSelectTimeSlot: (String) -> Unit,
    onToggleBarberBreak: (StaffModel, String, String, BarberBlockModel?) -> Unit,
    onContinueToSummary: () -> Unit,
    onBack: () -> Unit
) {
    val selectedStaff = activeStaff.firstOrNull { it.id == draft.selectedStaffId }
    val nowMillis = System.currentTimeMillis()
    var adminBreakMode by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        RaksTopHeader(
            title = "Gün ve Saat",
            showBack = true,
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (activeStaff.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RaksSectionLabel(text = "Personel")
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeStaff.forEach { staff ->
                            val isSelected = staff.id == draft.selectedStaffId
                            Surface(
                                onClick = { onSelectStaff(staff.id) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) EspressoInk else WarmCard,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (isSelected) EspressoInk else WarmBorder
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("dt_staff_${staff.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StaffAvatar(
                                        name = staff.name,
                                        photoBase64 = staff.photoBase64,
                                        size = 28.dp,
                                        selected = isSelected
                                    )
                                    Text(
                                        text = staff.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (isSelected) SandBackground else EspressoInk
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 7-Day Strip
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RaksSectionLabel(text = "Gün")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    days.forEach { day ->
                        val isSelected = draft.selectedDateIso == day.dateIso
                        Surface(
                            onClick = { onSelectDate(day.dateIso) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) EspressoInk else Color.Transparent,
                            border = BorderStroke(1.5.dp, EspressoInk),
                            modifier = Modifier
                                .heightIn(min = 56.dp)
                                .testTag("day_${day.dateIso}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = day.shortDayLabel,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (isSelected) SandBackground else EspressoInk
                                )
                                Text(
                                    text = day.dateLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) SandBackground.copy(alpha = 0.78f) else MutedTaupe
                                )
                            }
                        }
                    }
                }
            }

            if (isAdmin && selectedStaff != null) {
                RaksCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Berber Mola / Kapalı Saat Modu",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = EspressoInk
                            )
                            Text(
                                text = "Açıkken bir saate dokunarak mola/kapalı saat ekleyip kaldırabilirsiniz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedTaupe
                            )
                        }
                        Switch(
                            checked = adminBreakMode,
                            onCheckedChange = { adminBreakMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BrassGold
                            )
                        )
                    }
                }
            }

            // 4-column time slots grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RaksSectionLabel(
                        text = if (selectedStaff != null) "Saat (${selectedStaff.name})" else "Saat"
                    )
                    Text(
                        text = "${bookedSlotsMap.size} dolu",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrimsonRed
                    )
                }

                val rows = BarberCatalog.timeSlots.chunked(4)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowSlots ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowSlots.forEach { slot ->
                                val bookedBy = bookedSlotsMap[slot]
                                val blocked = blockedSlotsMap[slot]
                                val isPast = DateTimeUtils.isSlotPast(draft.selectedDateIso, slot, nowMillis)
                                val isWithinOneHour = DateTimeUtils.isWithinOneHour(
                                    draft.selectedDateIso,
                                    slot,
                                    nowMillis
                                )
                                val canAdminToggle = adminBreakMode && isAdmin && selectedStaff != null && bookedBy == null && !isPast
                                val isDisabled = isPast || bookedBy != null || (blocked != null && !canAdminToggle)
                                val isSelected = draft.selectedTimeSlot == slot && !isDisabled && !adminBreakMode

                                TimeSlotCell(
                                    slot = slot,
                                    bookedCustomerName = bookedBy?.customerName,
                                    blockedReason = blocked?.reason,
                                    isPast = isPast,
                                    isWithinOneHour = isWithinOneHour,
                                    isSelected = isSelected,
                                    clickableOverride = canAdminToggle,
                                    onClick = {
                                        if (canAdminToggle && selectedStaff != null) {
                                            onToggleBarberBreak(selectedStaff, draft.selectedDateIso, slot, blocked)
                                        } else if (!isDisabled) {
                                            onSelectTimeSlot(slot)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(4 - rowSlots.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            RaksCard(contentPadding = PaddingValues(14.dp)) {
                Text(
                    text = "Çizili saatler dolu, mola veya geçmiş. Dolu saatlerin altında randevuyu alan kişinin adı yazar. Kesikli çerçeveli saatlerde randevuya 1 saatten az kaldığı için iptal edilemez.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedTaupe
                )
            }

            // Live Occupied Appointments Card for selected day across all devices
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RaksSectionLabel(
                    text = "${DateTimeUtils.formatDisplayDay(draft.selectedDateIso)} · Dolu Randevular (${dayOccupiedAppointments.size})"
                )
                if (dayOccupiedAppointments.isEmpty()) {
                    RaksCard(contentPadding = PaddingValues(14.dp)) {
                        Text(
                            text = "Seçilen gün için henüz dolu randevu yok. Tüm müsait saatleri seçebilirsin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedTaupe
                        )
                    }
                } else {
                    RaksCard(contentPadding = PaddingValues(14.dp)) {
                        dayOccupiedAppointments.forEachIndexed { idx, appt ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = WarmBorder
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = SoftRedSurface,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = appt.timeSlot,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = CrimsonRed,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Person,
                                                contentDescription = "Müşteri",
                                                tint = EspressoInk,
                                                modifier = Modifier.height(15.dp)
                                            )
                                            Text(
                                                text = appt.customerName,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = EspressoInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "${appt.serviceName} · ${appt.staffName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedTaupe
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            RaksPrimaryButton(
                text = if (draft.selectedTimeSlot != null) {
                    "Randevu Özetine Geç (${draft.selectedTimeSlot})"
                } else {
                    "Saat Seçin"
                },
                onClick = onContinueToSummary,
                enabled = draft.selectedTimeSlot != null,
                testTag = "continue_to_summary_button"
            )
        }
    }
}

@Composable
private fun TimeSlotCell(
    slot: String,
    bookedCustomerName: String?,
    blockedReason: String?,
    isPast: Boolean,
    isWithinOneHour: Boolean,
    isSelected: Boolean,
    clickableOverride: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBooked = bookedCustomerName != null
    val isBlocked = blockedReason != null
    val isDisabled = isPast || isBooked || (isBlocked && !clickableOverride)
    val shape = RoundedCornerShape(12.dp)

    val bgColor = when {
        isSelected -> EspressoInk
        isBooked -> SoftRedSurface.copy(alpha = 0.72f)
        isBlocked -> WarmSurfaceAlt
        else -> Color.Transparent
    }
    val borderColor = when {
        isSelected -> EspressoInk
        isBooked -> CrimsonRed.copy(alpha = 0.45f)
        isBlocked -> BrassGold.copy(alpha = 0.5f)
        isPast -> DisabledBorder.copy(alpha = 0.6f)
        else -> EspressoInk
    }
    val textColor = when {
        isSelected -> SandBackground
        isBooked -> CrimsonRed
        isBlocked -> BrassGold
        isPast -> MutedTaupe.copy(alpha = 0.55f)
        else -> EspressoInk
    }

    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(shape)
            .then(
                if (!isDisabled || clickableOverride) Modifier.clickable(onClick = onClick) else Modifier
            )
            .testTag("slot_$slot")
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = shape,
            color = bgColor,
            border = if (!isDisabled && !isBlocked && isWithinOneHour && !isSelected) {
                null
            } else {
                BorderStroke(1.5.dp, borderColor)
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = slot,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (isPast || isBooked || isBlocked) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = textColor,
                        maxLines = 1
                    )
                    if (isBooked && bookedCustomerName != null) {
                        val compactName = bookedCustomerName
                            .split(" ")
                            .let { parts ->
                                if (parts.size >= 2) "${parts.first()} ${parts.last().first()}."
                                else parts.first()
                            }
                        Text(
                            text = compactName,
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (isBlocked) {
                        Text(
                            text = "Mola",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassGold,
                            maxLines = 1
                        )
                    } else if (!isPast && isWithinOneHour) {
                        Text(
                            text = "<1 sa",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassGold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (!isDisabled && !isBlocked && isWithinOneHour && !isSelected) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    color = EspressoInk,
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                )
            }
        }
    }
}
