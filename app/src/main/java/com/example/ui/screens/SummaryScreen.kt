package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.ReminderOption
import com.example.data.remote.StaffModel
import com.example.ui.components.CashOnlyBanner
import com.example.ui.components.RaksCard
import com.example.ui.components.RaksOptionChip
import com.example.ui.components.RaksPrimaryButton
import com.example.ui.components.RaksSectionLabel
import com.example.ui.components.RaksTopHeader
import com.example.ui.components.StaffAvatar
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCard
import com.example.ui.viewmodel.BookingDraftState
import com.example.util.DateTimeUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SummaryScreen(
    draft: BookingDraftState,
    staff: StaffModel?,
    onSelectReminder: (ReminderOption) -> Unit,
    onNoteChange: (String) -> Unit,
    onConfirmBooking: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { _ -> }
    )

    fun handleReminderSelect(option: ReminderOption) {
        if (option != ReminderOption.NONE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        onSelectReminder(option)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        RaksTopHeader(
            title = "Randevu Özeti",
            showBack = true,
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RaksCard(contentPadding = PaddingValues(16.dp)) {
                SummaryRow(label = "Ad Soyad", value = draft.customerName)
                if (draft.customerPhone.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    SummaryRow(label = "Telefon", value = draft.customerPhone)
                }
                Spacer(modifier = Modifier.height(10.dp))
                SummaryRow(
                    label = "Hizmet",
                    value = "${draft.selectedService.name} (${draft.selectedService.durationMinutes} dk)"
                )
                if (draft.selectedService.includesHair) {
                    Spacer(modifier = Modifier.height(10.dp))
                    SummaryRow(label = "Saç modeli", value = draft.selectedHairStyle)
                }
                if (draft.selectedService.includesBeard) {
                    Spacer(modifier = Modifier.height(10.dp))
                    SummaryRow(label = "Sakal modeli", value = draft.selectedBeardStyle)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Personel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedTaupe
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (staff != null) {
                            StaffAvatar(
                                name = staff.name,
                                photoBase64 = staff.photoBase64,
                                size = 26.dp
                            )
                        }
                        Text(
                            text = staff?.name ?: "—",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = EspressoInk
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                SummaryRow(
                    label = "Gün / saat",
                    value = "${DateTimeUtils.formatDisplayDay(draft.selectedDateIso)} · ${draft.selectedTimeSlot ?: "—"}"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = WarmBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ücret (Nakit)",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = EspressoInk
                    )
                    Text(
                        text = "${draft.selectedService.priceTl} ₺",
                        style = MaterialTheme.typography.headlineSmall,
                        color = EspressoInk
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = "Hatırlatıcı",
                        tint = BrassGold
                    )
                    RaksSectionLabel(text = "Randevu Hatırlatıcısı")
                }
                RaksCard(contentPadding = PaddingValues(14.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReminderOption.entries.forEach { option ->
                            RaksOptionChip(
                                label = option.label,
                                selected = draft.reminderOption == option,
                                onClick = { handleReminderSelect(option) },
                                testTag = "reminder_${option.name}"
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (draft.reminderOption == ReminderOption.NONE) {
                            "Bildirim hatırlatıcısı kapalı. İstersen daha sonra Randevular sekmesinden açabilirsin."
                        } else {
                            "Randevudan ${draft.reminderOption.label} telefonuna hatırlatma bildirimi gönderilir."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedTaupe
                    )
                }
            }

            OutlinedTextField(
                value = draft.customerNote,
                onValueChange = onNoteChange,
                label = { Text("Berbere Not (İsteğe bağlı)") },
                placeholder = { Text("Örn. Ense doğal kalsın, yanlar 2 numara") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EspressoInk,
                    unfocusedBorderColor = WarmBorder,
                    focusedContainerColor = WarmCard,
                    unfocusedContainerColor = WarmCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_note_input")
            )

            CashOnlyBanner()

            Text(
                text = "Randevuya 1 saatten fazla varsa istediğin zaman iptal edebilirsin. 1 saatten az kaldığında iptal edilemez.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedTaupe
            )

            RaksPrimaryButton(
                text = if (draft.isSubmitting) "Kaydediliyor..." else "Randevuyu Onayla",
                onClick = onConfirmBooking,
                enabled = !draft.isSubmitting,
                testTag = "confirm_booking_button"
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedTaupe
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = EspressoInk
        )
    }
}
