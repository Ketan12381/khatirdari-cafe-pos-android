package com.khatirdaricafe.pos.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.khatirdaricafe.pos.KhatirdariApp
import com.khatirdaricafe.pos.MainActivity
import com.khatirdaricafe.pos.R
import com.khatirdaricafe.pos.data.entity.InvoiceEntity
import com.khatirdaricafe.pos.model.InvoiceItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object BackupPrefs {
    private const val PREFS_NAME = "khatirdari_backup_prefs"
    private const val KEY_EMAIL = "backup_email"
    private const val KEY_AUTO_BACKUP = "auto_daily_backup"

    fun getEmail(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EMAIL, "") ?: ""

    fun setEmail(context: Context, email: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_EMAIL, email.trim()).apply()
    }

    fun isAutoBackupEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_BACKUP, false)

    fun setAutoBackupEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_AUTO_BACKUP, enabled).apply()
        if (enabled) scheduleDailyBackup(context) else cancelDailyBackup(context)
    }

    fun scheduleDailyBackup(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyBackupReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, 1001, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelDailyBackup(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyBackupReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, 1001, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun renderInvoicesToCache(context: Context, invoices: List<InvoiceEntity>): List<File> {
        val cacheDir = File(context.cacheDir, "invoices")
        if (!cacheDir.exists()) cacheDir.mkdirs()
        val gson = Gson()
        val listType = object : TypeToken<List<InvoiceItem>>() {}.type

        return invoices.map { invoice ->
            val file = File(cacheDir, "${invoice.invoiceNumber}.png")
            val items: List<InvoiceItem> = try {
                gson.fromJson(invoice.itemsJson, listType) ?: emptyList()
            } catch (_: Exception) {
                emptyList()
            }
            val bitmap = InvoiceRenderer.render(context, invoice, items)
            FileOutputStream(file).use { fos ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, fos)
            }
            if (!bitmap.isRecycled) bitmap.recycle()
            file
        }
    }
}

class DailyBackupReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = (context.applicationContext as KhatirdariApp).database
                val todayPrefix = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
                val todaysInvoices = db.invoiceDao().getInvoicesByDatePrefix(todayPrefix)
                if (todaysInvoices.isNotEmpty()) {
                    BackupPrefs.renderInvoicesToCache(context, todaysInvoices)
                    showBackupNotification(context, todaysInvoices.size, todayPrefix)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showBackupNotification(context: Context, count: Int, dateStr: String) {
        val channelId = "khatirdari_daily_backup"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Daily Bill Backup",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            nm.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", "history")
            putExtra("trigger_daily_upload", true)
        }
        val pi = PendingIntent.getActivity(
            context, 2001, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val email = BackupPrefs.getEmail(context)
        val desc = if (email.isNotBlank()) {
            "$count bills from $dateStr ready to upload to Drive / $email"
        } else {
            "$count bills from $dateStr ready to upload to Google Drive"
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_khatirdari_logo)
            .setContentTitle("Khatirdari Cafe — Daily Bill Backup")
            .setContentText(desc)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        nm.notify(3001, notification)
    }
}
