package com.example.ui.components

import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SmokingRooms
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.BarberCatalog
import com.example.data.remote.ShopSettingsModel
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.MutedTaupe
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SandBackground
import com.example.ui.theme.SoftGoldSurface
import com.example.ui.theme.SoftGreenSurface
import com.example.ui.theme.SoftRedSurface
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmCard

@Composable
fun RaksSectionLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.titleSmall,
        color = BrassGold,
        modifier = modifier
    )
}

@Composable
fun RaksTopHeader(
    title: String,
    eyebrow: String = "RAKS",
    showBack: Boolean = false,
    onBackClick: () -> Unit = {},
    onInfoClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (showBack) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("header_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = EspressoInk
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
            Column {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    color = BrassGold
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = EspressoInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (onInfoClick != null) {
            Surface(
                onClick = onInfoClick,
                shape = CircleShape,
                color = WarmCard,
                border = BorderStroke(1.dp, WarmBorder),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("shop_info_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Dükkan ve Profil Bilgileri",
                        tint = BrassGold
                    )
                }
            }
        }
    }
}

@Composable
fun RaksCard(
    modifier: Modifier = Modifier,
    borderColor: Color = WarmBorder,
    containerColor: Color = WarmCard,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun RaksOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val bgColor = if (selected) EspressoInk else Color.Transparent
    val contentColor = if (selected) SandBackground else EspressoInk
    val shape = RoundedCornerShape(12.dp)

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it },
        shape = shape,
        color = bgColor,
        border = BorderStroke(1.5.dp, EspressoInk)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun RaksPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "primary_button"
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BrassGold,
            contentColor = Color.White,
            disabledContainerColor = WarmBorder,
            disabledContentColor = MutedTaupe
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun RaksSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = EspressoInk,
    textColor: Color = EspressoInk,
    enabled: Boolean = true,
    testTag: String = "secondary_button"
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, if (enabled) borderColor else WarmBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = textColor,
            disabledContentColor = MutedTaupe
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StaffAvatar(
    name: String,
    photoBase64: String? = null,
    photoUriModel: Any? = null,
    size: Dp = 44.dp,
    selected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val initials = name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "R" }

    val decodedBytes = remember(photoBase64) {
        if (photoBase64.isNullOrBlank()) {
            null
        } else {
            runCatching { Base64.decode(photoBase64, Base64.DEFAULT) }.getOrNull()
        }
    }

    val model: Any? = photoUriModel ?: decodedBytes

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (selected) BrassGold else SoftGoldSurface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) BrassGold else WarmBorder,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = "$name fotoğrafı",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) Color.White else BrassGold
            )
        }
    }
}

@Composable
fun CashOnlyBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SoftGreenSurface,
        border = BorderStroke(1.dp, PineGreen.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Payments,
                contentDescription = "Nakit ödeme",
                tint = PineGreen
            )
            Text(
                text = "Online ödeme yok. Ücreti dükkanda nakit ödersin.",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = PineGreen
            )
        }
    }
}

@Composable
fun ShopAnnouncementBanner(
    settings: ShopSettingsModel?,
    todayBookingCount: Int,
    modifier: Modifier = Modifier
) {
    val isOpen = settings?.shopOpen ?: true
    val announcement = settings?.announcement.orEmpty()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isOpen) SoftGoldSurface else SoftRedSurface,
        border = BorderStroke(
            1.dp,
            if (isOpen) BrassGold.copy(alpha = 0.35f) else CrimsonRed.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Campaign,
                contentDescription = "Dükkan durumu",
                tint = if (isOpen) BrassGold else CrimsonRed
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isOpen) {
                        "Dükkan Açık · Bugün $todayBookingCount dolu randevu"
                    } else {
                        "Dükkan Şu An Randevuya Kapalı"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isOpen) EspressoInk else CrimsonRed
                )
                if (announcement.isNotBlank()) {
                    Text(
                        text = announcement,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedTaupe
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopInfoBottomSheet(
    userEmail: String?,
    visitCount: Long,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SandBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            RaksSectionLabel(text = "Dükkan ve Hesap")
            Text(
                text = BarberCatalog.SHOP_NAME,
                style = MaterialTheme.typography.headlineSmall,
                color = EspressoInk
            )

            RaksCard {
                if (!userEmail.isNullOrBlank()) {
                    ShopInfoRow(
                        icon = Icons.Outlined.Verified,
                        title = if (isAdmin) "Yönetici Hesabı ($userEmail)" else userEmail,
                        subtitle = "Raks Ziyaret Sayısı: $visitCount randevu"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = WarmBorder)
                }
                ShopInfoRow(
                    icon = Icons.Outlined.AccessTime,
                    title = "Çalışma Saatleri",
                    subtitle = BarberCatalog.SHOP_HOURS
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = WarmBorder)
                ShopInfoRow(
                    icon = Icons.Outlined.LocationOn,
                    title = "Adres",
                    subtitle = BarberCatalog.SHOP_ADDRESS
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = WarmBorder)
                ShopInfoRow(
                    icon = Icons.Outlined.Phone,
                    title = "Telefon & WhatsApp",
                    subtitle = BarberCatalog.SHOP_PHONE
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = WarmBorder)
                ShopInfoRow(
                    icon = Icons.Outlined.SmokingRooms,
                    title = "Dinlenme Alanı",
                    subtitle = "Dükkanda sigara içilebilen ayrı bir alan mevcut."
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = WarmBorder)
                ShopInfoRow(
                    icon = Icons.Outlined.Payments,
                    title = "Ödeme Şekli",
                    subtitle = "Online ödeme yok. Yalnızca dükkanda nakit ödeme kabul edilir."
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("call_shop_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Call,
                        contentDescription = "Ara",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Dükkanı Ara", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onWhatsAppClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, PineGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PineGreen),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("whatsapp_shop_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Chat,
                        contentDescription = "WhatsApp",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", maxLines = 1)
                }
            }

            OutlinedButton(
                onClick = onSignOutClick,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CrimsonRed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = "Çıkış yap",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Google Hesabından Çıkış Yap")
            }
        }
    }
}

@Composable
private fun ShopInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = BrassGold,
            modifier = Modifier.padding(top = 2.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = EspressoInk
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MutedTaupe
            )
        }
    }
}

@Composable
fun ShopQuickContactCard(
    subtitle: String = "Sorularınız veya özel talepleriniz için doğrudan ulaşın (${BarberCatalog.SHOP_PHONE})",
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RaksCard(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        RaksSectionLabel(text = "Hızlı İletişim")
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MutedTaupe
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCallClick,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, EspressoInk),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = EspressoInk),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("quick_call_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Call,
                    contentDescription = "Ara",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Hemen Ara",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = onWhatsAppClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PineGreen,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("quick_whatsapp_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Chat,
                    contentDescription = "WhatsApp Sohbet",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "WhatsApp",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

