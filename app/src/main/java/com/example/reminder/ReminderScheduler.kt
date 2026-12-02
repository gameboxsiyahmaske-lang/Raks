package com.example.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.CalendarContract
import com.example.R
import com.example.data.model.BarberCatalog
import com.example.data.remote.AppointmentModel

object ReminderScheduler {
    const val CHANNEL_ID = "raks_appointment_reminders"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = context.getString(R.string.reminder_channel_name)
            val description = context.getString(R.string.reminder_channel_desc)
            val channel = NotificationChannel(
                CHANNEL_ID,
                name,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                this.description = description
            }
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleReminder(
        context: Context,
        appointment: AppointmentModel,
        minutesBefore: Int?
    ) {
        if (minutesBefore == null) {
            cancelReminder(context, appointment.id)
            return
        }
        ensureNotificationChannel(context)

        val triggerMillis = appointment.startEpochMillis - (minutesBefore * 60_000L)
        val now = System.currentTimeMillis()
        val effectiveTrigger = when {
            appointment.startEpochMillis <= now -> return
            triggerMillis <= now -> now + 5_000L
            else -> triggerMillis
        }

        val pendingIntent = buildPendingIntent(context, appointment, minutesBefore)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                effectiveTrigger,
                pendingIntent
            )
        } else {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    effectiveTrigger,
                    pendingIntent
                )
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    effectiveTrigger,
                    pendingIntent
                )
            }
        }
    }

    fun cancelReminder(context: Context, appointmentId: String) {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            appointmentId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }

    fun buildCalendarInsertIntent(appointment: AppointmentModel): Intent {
        val endMillis = appointment.startEpochMillis + appointment.durationMinutes * 60_000L
        val description = buildString {
            append("Müşteri: ${appointment.customerName}\n")
            append("Hizmet: ${appointment.serviceName}\n")
            append("Saç: ${appointment.hairStyle} · Sakal: ${appointment.beardStyle}\n")
            append("Personel: ${appointment.staffName}\n")
            append("Ödeme: Dükkanda Nakit (${appointment.priceTl} ₺)")
            if (!appointment.note.isNullOrBlank()) {
                append("\nNot: ${appointment.note}")
            }
        }
        return Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(
                CalendarContract.Events.TITLE,
                "${BarberCatalog.SHOP_NAME} · ${appointment.serviceName}"
            )
            putExtra(CalendarContract.Events.EVENT_LOCATION, BarberCatalog.SHOP_ADDRESS)
            putExtra(CalendarContract.Events.DESCRIPTION, description)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, appointment.startEpochMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
        }
    }

    private fun buildPendingIntent(
        context: Context,
        appointment: AppointmentModel,
        minutesBefore: Int
    ): PendingIntent {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            putExtra(
                ReminderBroadcastReceiver.EXTRA_APPOINTMENT_ID,
                appointment.id.hashCode().toLong()
            )
            putExtra(ReminderBroadcastReceiver.EXTRA_CUSTOMER_NAME, appointment.customerName)
            putExtra(ReminderBroadcastReceiver.EXTRA_SERVICE_NAME, appointment.serviceName)
            putExtra(ReminderBroadcastReceiver.EXTRA_STAFF_NAME, appointment.staffName)
            putExtra(ReminderBroadcastReceiver.EXTRA_TIME_SLOT, appointment.timeSlot)
            putExtra(ReminderBroadcastReceiver.EXTRA_PRICE_TL, appointment.priceTl.toInt())
            putExtra(ReminderBroadcastReceiver.EXTRA_MINUTES_BEFORE, minutesBefore)
        }
        return PendingIntent.getBroadcast(
            context,
            appointment.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
