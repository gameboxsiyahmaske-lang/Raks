package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ReminderOption
import com.example.data.remote.AppointmentModel
import com.example.reminder.ReminderScheduler
import com.example.ui.components.RaksCard
import com.example.ui.components.RaksPrimaryButton
import com.example.ui.components.RaksSectionLabel
import com.example.ui.components.RaksSecondaryButton
import com.example.ui.components.ShopQuickContactCard
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SoftGreenSurface
import com.example.util.DateTimeUtils

@Composable
fun SuccessScreen(
    bookedPair: Pair<AppointmentModel, ReminderOption>?,
    onGoToAppointments: () -> Unit,
    onNewBooking: () -> Unit,
    onCallShop: () -> Unit,
    onWhatsAppShop: (AppointmentModel?) -> Unit
) {
    val context = LocalContext.current
    var animateIn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animateIn = true }

    val badgeScale by animateFloatAsState(
        targetValue = if (animateIn) 1f else 0.6f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "success_badge_scale"
    )

    val appointment = bookedPair?.first
    val reminderOption = bookedPair?.second ?: ReminderOption.NONE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .scale(badgeScale)
                .clip(CircleShape)
                .background(PineGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Randevu onaylandı",
                tint = Color.White,
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        RaksSectionLabel(text = "RAKS")
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Randevun alındı",
            style = MaterialTheme.typography.displaySmall,
            color = EspressoInk,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (appointment != null) {
            RaksCard(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "${DateTimeUtils.formatDisplayDay(appointment.dateIso)} · ${appointment.timeSlot}",
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoInk
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Müşteri: ${appointment.customerName}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = BrassGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${appointment.serviceName} · ${appointment.staffName}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = EspressoInk
                )
                if (appointment.hairStyle != "—" || appointment.beardStyle != "—") {
                    Text(
                        text = listOf(appointment.hairStyle, appointment.beardStyle)
                            .filter { it != "—" }
                            .joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedTaupe
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${appointment.priceTl} ₺",
                        style = MaterialTheme.typography.titleMedium,
                        color = EspressoInk
                    )
                    Text(
                        text = " · ücreti dükkanda nakit ödersin",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedTaupe
                    )
                }

                if (reminderOption != ReminderOption.NONE) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = SoftGreenSurface,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = "Hatırlatıcı aktif",
                                tint = PineGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Hatırlatıcı aktif (${reminderOption.label})",
                                style = MaterialTheme.typography.labelMedium,
                                color = PineGreen
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            RaksSecondaryButton(
                text = "Cihaz Takvimine Ekle",
                onClick = {
                    val intent = ReminderScheduler.buildCalendarInsertIntent(appointment)
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.fillMaxWidth(),
                borderColor = BrassGold,
                textColor = BrassGold,
                testTag = "add_to_calendar_button"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        RaksPrimaryButton(
            text = "Randevularım & Dolu Saatler",
            onClick = onGoToAppointments,
            testTag = "go_to_appointments_button"
        )

        Spacer(modifier = Modifier.height(10.dp))

        RaksSecondaryButton(
            text = "Yeni randevu al",
            onClick = onNewBooking,
            modifier = Modifier.fillMaxWidth(),
            testTag = "new_booking_button"
        )

        Spacer(modifier = Modifier.height(14.dp))

        ShopQuickContactCard(
            subtitle = "Değişiklik veya yol tarifi için WhatsApp'tan yazabilir ya da arayabilirsiniz.",
            onCallClick = onCallShop,
            onWhatsAppClick = { onWhatsAppShop(appointment) }
        )
    }
}
