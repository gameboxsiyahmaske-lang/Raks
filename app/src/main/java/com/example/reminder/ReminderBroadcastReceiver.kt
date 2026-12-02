package com.example.reminder

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appointmentId = intent.getLongExtra(EXTRA_APPOINTMENT_ID, 0L)
        val customerName = intent.getStringExtra(EXTRA_CUSTOMER_NAME).orEmpty()
        val serviceName = intent.getStringExtra(EXTRA_SERVICE_NAME).orEmpty()
        val staffName = intent.getStringExtra(EXTRA_STAFF_NAME).orEmpty()
        val timeSlot = intent.getStringExtra(EXTRA_TIME_SLOT).orEmpty()
        val priceTl = intent.getIntExtra(EXTRA_PRICE_TL, 0)
        val minutesBefore = intent.getIntExtra(EXTRA_MINUTES_BEFORE, 60)

        ReminderScheduler.ensureNotificationChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            appointmentId.toInt(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val leadText = when (minutesBefore) {
            30 -> "30 dakika sonra"
            120 -> "2 saat sonra"
            else -> "1 saat sonra"
        }

        val title = "Raks Berber · Randevun Yaklaşıyor"
        val body = buildString {
            if (customerName.isNotBlank()) append("$customerName, ")
            append("$leadText ($timeSlot) $serviceName randevun var. ")
            append("Berber: $staffName · Nakit: $priceTl ₺")
        }

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(appointmentId.toInt().coerceAtLeast(1), notification)
    }

    companion object {
        const val EXTRA_APPOINTMENT_ID = "extra_appointment_id"
        const val EXTRA_CUSTOMER_NAME = "extra_customer_name"
        const val EXTRA_SERVICE_NAME = "extra_service_name"
        const val EXTRA_STAFF_NAME = "extra_staff_name"
        const val EXTRA_TIME_SLOT = "extra_time_slot"
        const val EXTRA_PRICE_TL = "extra_price_tl"
        const val EXTRA_MINUTES_BEFORE = "extra_minutes_before"
    }
}
