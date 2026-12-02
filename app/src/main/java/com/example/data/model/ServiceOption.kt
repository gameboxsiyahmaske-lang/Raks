package com.example.data.model

data class ServiceItem(
    val id: String,
    val name: String,
    val priceTl: Int,
    val durationMinutes: Int,
    val subtitle: String,
    val includesBeard: Boolean,
    val includesHair: Boolean
)

enum class ReminderOption(val minutesBefore: Int?, val label: String) {
    NONE(null, "Hatırlatıcı Yok"),
    MIN_30(30, "30 dk önce"),
    HOUR_1(60, "1 saat önce"),
    HOUR_2(120, "2 saat önce");

    companion object {
        fun fromMinutes(minutes: Int?): ReminderOption =
            entries.firstOrNull { it.minutesBefore == minutes } ?: NONE
    }
}

object BarberCatalog {
    val services = listOf(
        ServiceItem(
            id = "haircut",
            name = "Saç Kesimi",
            priceTl = 300,
            durationMinutes = 30,
            subtitle = "Yıkama & fön dahil klasik veya modern kesim",
            includesBeard = false,
            includesHair = true
        ),
        ServiceItem(
            id = "beard",
            name = "Sakal",
            priceTl = 150,
            durationMinutes = 20,
            subtitle = "Şekillendirme, sıcak havlu & ustura",
            includesBeard = true,
            includesHair = false
        ),
        ServiceItem(
            id = "full_care",
            name = "Komple Bakım (Saç + Sakal)",
            priceTl = 400,
            durationMinutes = 45,
            subtitle = "Saç kesimi, sakal tasarımı ve bakım toniği",
            includesBeard = true,
            includesHair = true
        ),
        ServiceItem(
            id = "kids_cut",
            name = "Çocuk Tıraşı",
            priceTl = 200,
            durationMinutes = 25,
            subtitle = "Özenli çocuk saç kesimi",
            includesBeard = false,
            includesHair = true
        ),
        ServiceItem(
            id = "wash_mask",
            name = "Yıkama, Fön & Siyah Maske",
            priceTl = 150,
            durationMinutes = 20,
            subtitle = "Hızlı tazelenme ve cilt bakımı",
            includesBeard = false,
            includesHair = false
        )
    )

    val hairStyles = listOf(
        "Sade",
        "Fade",
        "Klasik",
        "Makine tıraşı",
        "Uzun kesim",
        "Taper"
    )

    val beardStyles = listOf(
        "Sade",
        "Şekilli",
        "Ustura tıraşı",
        "İstemiyorum"
    )

    val timeSlots = listOf(
        "09:00", "09:30", "10:00", "10:30",
        "11:00", "11:30", "12:00", "12:30",
        "13:00", "13:30", "14:00", "14:30",
        "15:00", "15:30", "16:00", "16:30",
        "17:00", "17:30", "18:00", "18:30",
        "19:00", "19:30", "20:00", "20:30",
        "21:00", "21:30", "22:00", "22:30",
        "23:00"
    )

    const val SHOP_NAME = "Raks Berber"
    const val SHOP_ADDRESS = "Merkez Mah. Atatürk Cad. No: 24"
    const val SHOP_HOURS = "Her gün 09:00 – 23:00"
    const val SHOP_PHONE = "+90 545 732 37 00"
    const val SHOP_PHONE_RAW = "+905457323700"
    const val SHOP_WHATSAPP_DIGITS = "905457323700"
}
