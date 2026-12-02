package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SmokingRooms
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.BarberCatalog
import com.example.data.model.ServiceItem
import com.example.data.remote.ShopSettingsModel
import com.example.data.remote.StaffModel
import com.example.ui.components.RaksCard
import com.example.ui.components.RaksOptionChip
import com.example.ui.components.RaksPrimaryButton
import com.example.ui.components.RaksSectionLabel
import com.example.ui.components.RaksTopHeader
import com.example.ui.components.ShopAnnouncementBanner
import com.example.ui.components.ShopQuickContactCard
import com.example.ui.components.StaffAvatar
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.SandBackground
import com.example.ui.theme.SoftGoldSurface
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCard
import com.example.ui.viewmodel.BookingDraftState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingScreen(
    draft: BookingDraftState,
    activeStaff: List<StaffModel>,
    shopSettings: ShopSettingsModel?,
    todayBookingCount: Int,
    visitCount: Long,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSelectService: (ServiceItem) -> Unit,
    onSelectHairStyle: (String) -> Unit,
    onSelectBeardStyle: (String) -> Unit,
    onSelectStaff: (String) -> Unit,
    onContinueClick: () -> Unit,
    onOpenShopInfo: () -> Unit,
    onCallShop: () -> Unit,
    onWhatsAppShop: () -> Unit
) {
    val shopOpen = shopSettings?.shopOpen ?: true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        RaksTopHeader(
            title = "Randevu Al",
            onInfoClick = onOpenShopInfo
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Live shop status & announcement
            ShopAnnouncementBanner(
                settings = shopSettings,
                todayBookingCount = todayBookingCount
            )

            // Loyalty badge if returning customer
            if (visitCount > 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftGoldSurface,
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.StarOutline,
                            contentDescription = "Sadakat",
                            tint = BrassGold
                        )
                        Text(
                            text = "Tekrar hoş geldin! Raks'ta $visitCount randevun kayıtlı.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = EspressoInk
                        )
                    }
                }
            }

            // 1. Customer Ad Soyad (Mandatory for every booking!)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RaksSectionLabel(text = "Müşteri Bilgisi")
                RaksCard(contentPadding = PaddingValues(14.dp)) {
                    OutlinedTextField(
                        value = draft.customerName,
                        onValueChange = onNameChange,
                        label = { Text("Ad Soyad *") },
                        placeholder = { Text("Örn. Ahmet Yılmaz") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "Ad Soyad",
                                tint = BrassGold
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EspressoInk,
                            unfocusedBorderColor = WarmBorder,
                            focusedContainerColor = WarmCard,
                            unfocusedContainerColor = WarmCard
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_name_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draft.customerPhone,
                        onValueChange = onPhoneChange,
                        label = { Text("Telefon (Sadece size özel, isteğe bağlı)") },
                        placeholder = { Text("05XX XXX XX XX") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = "Telefon",
                                tint = MutedTaupe
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EspressoInk,
                            unfocusedBorderColor = WarmBorder,
                            focusedContainerColor = WarmCard,
                            unfocusedContainerColor = WarmCard
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_phone_input")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ad ve soyadınız diğer cihazlardaki dolu randevu listesinde görünür; telefon numaranız gizli tutulur.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedTaupe
                    )
                }
            }

            // 2. Hizmet Seçimi
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RaksSectionLabel(text = "Hizmet")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BarberCatalog.services.forEach { service ->
                        val selected = draft.selectedService.id == service.id
                        val shape = RoundedCornerShape(12.dp)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(shape)
                                .clickable { onSelectService(service) }
                                .testTag("service_${service.id}"),
                            shape = shape,
                            color = if (selected) EspressoInk else Color.Transparent,
                            border = BorderStroke(1.5.dp, EspressoInk)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = service.name,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (selected) SandBackground else EspressoInk
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Schedule,
                                            contentDescription = "Süre",
                                            tint = if (selected) SandBackground.copy(alpha = 0.75f) else MutedTaupe,
                                            modifier = Modifier.height(14.dp)
                                        )
                                        Text(
                                            text = "${service.durationMinutes} dk · ${service.subtitle}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) SandBackground.copy(alpha = 0.78f) else MutedTaupe
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "${service.priceTl} ₺",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) SandBackground else EspressoInk
                                )
                            }
                        }
                    }
                }
            }

            // 3. Saç Modeli
            AnimatedVisibility(visible = draft.selectedService.includesHair) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RaksSectionLabel(text = "Saç Modeli")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BarberCatalog.hairStyles.forEach { style ->
                            RaksOptionChip(
                                label = style,
                                selected = draft.selectedHairStyle == style,
                                onClick = { onSelectHairStyle(style) },
                                testTag = "hair_$style"
                            )
                        }
                    }
                }
            }

            // 4. Sakal Modeli
            AnimatedVisibility(visible = draft.selectedService.includesBeard) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RaksSectionLabel(text = "Sakal Modeli")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BarberCatalog.beardStyles.forEach { style ->
                            RaksOptionChip(
                                label = style,
                                selected = draft.selectedBeardStyle == style,
                                onClick = { onSelectBeardStyle(style) },
                                testTag = "beard_$style"
                            )
                        }
                    }
                }
            }

            // 5. Personel Seçimi (synced photos!)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RaksSectionLabel(text = "Personel")
                if (activeStaff.isEmpty()) {
                    RaksCard {
                        Text(
                            text = "Müsait personel yükleniyor veya tüm personel izinli görünüyor.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedTaupe
                        )
                    }
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        activeStaff.forEach { staff ->
                            val selected = draft.selectedStaffId == staff.id
                            val shape = RoundedCornerShape(14.dp)
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 56.dp)
                                    .clip(shape)
                                    .clickable { onSelectStaff(staff.id) }
                                    .testTag("staff_chip_${staff.id}"),
                                shape = shape,
                                color = if (selected) EspressoInk else WarmCard,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (selected) EspressoInk else WarmBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    StaffAvatar(
                                        name = staff.name,
                                        photoBase64 = staff.photoBase64,
                                        size = 38.dp,
                                        selected = selected
                                    )
                                    Column {
                                        Text(
                                            text = staff.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = if (selected) SandBackground else EspressoInk
                                        )
                                        Text(
                                            text = staff.role,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) SandBackground.copy(alpha = 0.72f) else MutedTaupe
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.SmokingRooms,
                    contentDescription = "Sigara alanı",
                    tint = MutedTaupe
                )
                Text(
                    text = "Dükkanda sigara içilebilen bir alan var · Ödeme dükkanda nakittir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedTaupe
                )
            }

            RaksPrimaryButton(
                text = if (shopOpen) "Gün ve saat seç" else "Dükkan Kapalı",
                onClick = onContinueClick,
                enabled = activeStaff.isNotEmpty() && shopOpen,
                testTag = "continue_to_datetime_button"
            )

            ShopQuickContactCard(
                onCallClick = onCallShop,
                onWhatsAppClick = onWhatsAppShop
            )
        }
    }
}
