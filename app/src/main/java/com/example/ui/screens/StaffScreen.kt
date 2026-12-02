package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.data.remote.AppointmentModel
import com.example.data.remote.ShopSettingsModel
import com.example.data.remote.StaffModel
import com.example.ui.components.RaksCard
import com.example.ui.components.RaksPrimaryButton
import com.example.ui.components.RaksSecondaryButton
import com.example.ui.components.RaksSectionLabel
import com.example.ui.components.RaksTopHeader
import com.example.ui.components.StaffAvatar
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SoftGoldSurface
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCard
import com.example.ui.viewmodel.UiState
import com.example.util.DateTimeUtils

@Composable
fun StaffScreen(
    staffUiState: UiState<List<StaffModel>>,
    staffList: List<StaffModel>,
    allAppointments: List<AppointmentModel>,
    shopSettings: ShopSettingsModel?,
    isAdmin: Boolean,
    canManageStaff: (StaffModel) -> Boolean,
    onAddStaff: (name: String, role: String, hours: String, photoUri: Uri?) -> Unit,
    onUpdateStaffPhoto: (StaffModel, Uri) -> Unit,
    onToggleStaffActive: (StaffModel) -> Unit,
    onRemoveStaff: (StaffModel) -> Unit,
    onUpdateShopSettings: (announcement: String, shopOpen: Boolean) -> Unit,
    onOpenShopInfo: () -> Unit
) {
    var newName by remember { mutableStateOf("") }
    var newRole by remember { mutableStateOf("") }
    var newHours by remember { mutableStateOf("09:00 - 23:00") }
    var pendingNewStaffPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var editingPhotoForStaffId by remember { mutableStateOf<String?>(null) }

    var announcementInput by remember { mutableStateOf(shopSettings?.announcement.orEmpty()) }
    var shopOpenInput by remember { mutableStateOf(shopSettings?.shopOpen ?: true) }

    LaunchedEffect(shopSettings?.announcement, shopSettings?.shopOpen) {
        if (shopSettings != null) {
            announcementInput = shopSettings.announcement
            shopOpenInput = shopSettings.shopOpen
        }
    }

    val newStaffPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                pendingNewStaffPhotoUri = uri
            }
        }
    )

    val existingStaffPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            val targetId = editingPhotoForStaffId
            editingPhotoForStaffId = null
            val targetStaff = staffList.firstOrNull { it.id == targetId }
            if (uri != null && targetStaff != null) {
                onUpdateStaffPhoto(targetStaff, uri)
            }
        }
    )

    val todayIso = DateTimeUtils.todayIso()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        RaksTopHeader(
            title = "Personel",
            onInfoClick = onOpenShopInfo
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (isAdmin) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RaksSectionLabel(text = "Dükkan Yönetimi (Yönetici)")
                    RaksCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Dükkan Randevuya Açık",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = EspressoInk
                                )
                                Text(
                                    text = if (shopOpenInput) "Müşteriler yeni randevu alabilir." else "Randevu alma geçici olarak durduruldu.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedTaupe
                                )
                            }
                            Switch(
                                checked = shopOpenInput,
                                onCheckedChange = { shopOpenInput = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = PineGreen
                                ),
                                modifier = Modifier.testTag("shop_open_switch")
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = announcementInput,
                            onValueChange = { announcementInput = it },
                            label = { Text("Dükkan Duyurusu") },
                            placeholder = { Text("Örn. Bayram öncesi gece 01:00'e kadar açığız") },
                            maxLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EspressoInk,
                                unfocusedBorderColor = WarmBorder,
                                focusedContainerColor = WarmCard,
                                unfocusedContainerColor = WarmCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shop_announcement_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        RaksPrimaryButton(
                            text = "Duyuru ve Durumu Kaydet",
                            onClick = { onUpdateShopSettings(announcementInput, shopOpenInput) },
                            testTag = "save_shop_settings_button"
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RaksSectionLabel(text = "Personel Listesi (${staffList.size})")

                when (staffUiState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = BrassGold)
                        }
                    }

                    is UiState.Error -> {
                        RaksCard(borderColor = CrimsonRed) {
                            Text(
                                text = "Personel listesi yüklenemedi: ${staffUiState.message}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonRed
                            )
                        }
                    }

                    is UiState.Success -> {
                        staffList.forEach { staff ->
                            val todayCount = allAppointments.count {
                                it.staffId == staff.id &&
                                    it.dateIso == todayIso &&
                                    it.status == AppointmentModel.STATUS_CONFIRMED
                            }
                            val canManage = canManageStaff(staff)

                            RaksCard(contentPadding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(58.dp)
                                                .then(
                                                    if (canManage) {
                                                        Modifier.clickable {
                                                            editingPhotoForStaffId = staff.id
                                                            existingStaffPhotoPicker.launch(
                                                                PickVisualMediaRequest(
                                                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                                                )
                                                            )
                                                        }
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                                .testTag("change_photo_${staff.id}")
                                        ) {
                                            StaffAvatar(
                                                name = staff.name,
                                                photoBase64 = staff.photoBase64,
                                                size = 56.dp,
                                                selected = staff.active
                                            )
                                            if (canManage) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .align(Alignment.BottomEnd)
                                                        .clip(CircleShape)
                                                        .background(EspressoInk),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.CameraAlt,
                                                        contentDescription = "Fotoğraf değiştir",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Column {
                                            Text(
                                                text = staff.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = EspressoInk
                                            )
                                            Text(
                                                text = staff.role,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedTaupe
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Schedule,
                                                    contentDescription = "Çalışma saati",
                                                    tint = BrassGold,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = "${staff.workingHours} · Bugün $todayCount randevu",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = BrassGold
                                                )
                                            }
                                        }
                                    }

                                    if (canManage) {
                                        Switch(
                                            checked = staff.active,
                                            onCheckedChange = { onToggleStaffActive(staff) },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = PineGreen
                                            ),
                                            modifier = Modifier.testTag("staff_active_switch_${staff.id}")
                                        )
                                    }
                                }

                                if (canManage) {
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RaksSecondaryButton(
                                            text = if (staff.photoBase64.isNullOrBlank()) {
                                                "Fotoğraf Ekle"
                                            } else {
                                                "Fotoğrafı Değiştir"
                                            },
                                            onClick = {
                                                editingPhotoForStaffId = staff.id
                                                existingStaffPhotoPicker.launch(
                                                    PickVisualMediaRequest(
                                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                                    )
                                                )
                                            },
                                            borderColor = BrassGold,
                                            textColor = BrassGold,
                                            modifier = Modifier.weight(1f),
                                            testTag = "staff_photo_button_${staff.id}"
                                        )
                                        RaksSecondaryButton(
                                            text = "Çıkar",
                                            onClick = { onRemoveStaff(staff) },
                                            enabled = staffList.size > 1,
                                            borderColor = CrimsonRed,
                                            textColor = CrimsonRed,
                                            testTag = "remove_staff_${staff.id}"
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (staff.active) "Durum: Müsait · Dükkan personeli" else "Durum: İzinli",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedTaupe
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RaksSectionLabel(text = "Yeni Personel Ekle")
                RaksCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            onClick = {
                                newStaffPhotoPicker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                            shape = CircleShape,
                            color = SoftGoldSurface,
                            border = BorderStroke(1.5.dp, BrassGold),
                            modifier = Modifier
                                .size(68.dp)
                                .testTag("new_staff_photo_picker")
                        ) {
                            if (pendingNewStaffPhotoUri != null) {
                                StaffAvatar(
                                    name = newName.ifBlank { "P" },
                                    photoUriModel = pendingNewStaffPhotoUri,
                                    size = 68.dp,
                                    selected = true
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.AddAPhoto,
                                        contentDescription = "Personel fotoğrafı seç",
                                        tint = BrassGold,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (pendingNewStaffPhotoUri == null) {
                                    "Personel Fotoğrafı Ekle"
                                } else {
                                    "Fotoğraf Seçildi"
                                },
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = EspressoInk
                            )
                            Text(
                                text = "Seçilen fotoğraf buluta kaydedilir ve tüm cihazlarda görünür.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedTaupe
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Yeni personel adı soyadı *") },
                        placeholder = { Text("Ad Soyad") },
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
                            .testTag("new_staff_name_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newRole,
                            onValueChange = { newRole = it },
                            label = { Text("Uzmanlık") },
                            placeholder = { Text("Usta Berber") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EspressoInk,
                                unfocusedBorderColor = WarmBorder,
                                focusedContainerColor = WarmCard,
                                unfocusedContainerColor = WarmCard
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("new_staff_role_input")
                        )
                        OutlinedTextField(
                            value = newHours,
                            onValueChange = { newHours = it },
                            label = { Text("Saatler") },
                            placeholder = { Text("09:00 - 23:00") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EspressoInk,
                                unfocusedBorderColor = WarmBorder,
                                focusedContainerColor = WarmCard,
                                unfocusedContainerColor = WarmCard
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("new_staff_hours_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    RaksPrimaryButton(
                        text = "+ Personel Ekle",
                        onClick = {
                            if (newName.isNotBlank()) {
                                onAddStaff(newName, newRole, newHours, pendingNewStaffPhotoUri)
                                newName = ""
                                newRole = ""
                                pendingNewStaffPhotoUri = null
                            } else {
                                onAddStaff("", newRole, newHours, null)
                            }
                        },
                        testTag = "add_staff_button"
                    )
                }
            }

            Text(
                text = "En az 1 personel kalmalı. Son personel çıkarılamaz.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedTaupe
            )

            RaksCard(contentPadding = PaddingValues(14.dp)) {
                RaksSectionLabel(text = "Ödeme ve Dükkan Kuralları")
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Payments,
                        contentDescription = "Nakit ödeme",
                        tint = PineGreen
                    )
                    Text(
                        text = "Uygulamada online ödeme bulunmaz; tüm hizmet ücretleri dükkanda nakit olarak ödenir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedTaupe
                    )
                }
            }
        }
    }
}
