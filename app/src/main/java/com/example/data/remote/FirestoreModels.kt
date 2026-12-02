package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val phone: String? = null,
    val preferredHairStyle: String = "Fade",
    val preferredBeardStyle: String = "Ustura tıraşı",
    val favoriteStaffId: String? = null,
    val visitCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StaffModel(
    @DocumentId val id: String = "",
    val shopId: String = SHOP_ID,
    val name: String = "",
    val role: String = "Usta Berber",
    val workingHours: String = "09:00 - 23:00",
    val photoBase64: String? = null,
    val active: Boolean = true,
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val SHOP_ID = "raks_main"
    }
}

@Keep
@IgnoreExtraProperties
data class AppointmentModel(
    @DocumentId val id: String = "",
    val shopId: String = StaffModel.SHOP_ID,
    val userId: String = "",
    val customerName: String = "",
    val serviceId: String = "",
    val serviceName: String = "",
    val priceTl: Long = 0L,
    val durationMinutes: Long = 30L,
    val hairStyle: String = "Fade",
    val beardStyle: String = "—",
    val staffId: String = "",
    val staffName: String = "",
    val dateIso: String = "",
    val timeSlot: String = "",
    val startEpochMillis: Long = 0L,
    val note: String? = null,
    val status: String = STATUS_CONFIRMED,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val STATUS_CONFIRMED = "CONFIRMED"
        const val STATUS_CANCELLED = "CANCELLED"
    }
}

@Keep
@IgnoreExtraProperties
data class BarberBlockModel(
    @DocumentId val id: String = "",
    val shopId: String = StaffModel.SHOP_ID,
    val staffId: String = "",
    val staffName: String = "",
    val dateIso: String = "",
    val timeSlot: String = "",
    val reason: String = "Mola",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ShopSettingsModel(
    @DocumentId val id: String = "",
    val shopId: String = StaffModel.SHOP_ID,
    val announcement: String = "",
    val shopOpen: Boolean = true,
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
