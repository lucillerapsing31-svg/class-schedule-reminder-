package com.example.classschedulereminder.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Base64
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.math.ceil
import kotlin.math.floor

import com.example.classschedulereminder.*
import com.example.classschedulereminder.data.*
import com.example.classschedulereminder.ui.theme.*
import com.example.classschedulereminder.ui.components.*
import com.example.classschedulereminder.auth.*
import com.example.classschedulereminder.home.*
import com.example.classschedulereminder.classes.*
import com.example.classschedulereminder.tasks.*
import com.example.classschedulereminder.smart.*
import com.example.classschedulereminder.settings.*
import com.example.classschedulereminder.share.*

internal object Alarms {
    private val VIBRATION_PATTERN = longArrayOf(0, 500, 250, 500)
    private const val DEFAULT_SOUND_CHANNEL = "class_reminders_default_sound_v2"
    private const val DEFAULT_SOUND_VIBRATE_CHANNEL = "class_reminders_default_sound_vibrate_v2"
    private const val SILENT_CHANNEL = "class_reminders_silent_v2"
    private const val SILENT_VIBRATE_CHANNEL = "class_reminders_silent_vibrate_v2"

    private data class ChannelSpec(
        val id: String,
        val name: String,
        val withSound: Boolean,
        val withVibration: Boolean
    )

    fun isQuietHours(settings: SettingsEntity, now: Calendar = Calendar.getInstance()): Boolean {
        if (!settings.quietHoursOn) return false
        val minute = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val start = settings.quietStartMin
        val end = settings.quietEndMin
        return if (start == end) false
        else if (start < end) minute in start until end
        else minute >= start || minute < end
    }

    private fun manager(context: Context) =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private fun pending(
        context: Context, action: String, requestCode: Int, userId: Int, classId: Int, day: Int
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_USER_ID, userId)
            putExtra(EXTRA_CLASS_ID, classId)
            putExtra(EXTRA_DAY, day)
        }
        return PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun pendingTask(
        context: Context, action: String, requestCode: Int, userId: Int, taskId: Int
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_USER_ID, userId)
            putExtra(EXTRA_TASK_ID, taskId)
        }
        return PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    suspend fun scheduleTask(context: Context, userId: Int, task: TaskEntity) =
        withContext(Dispatchers.IO) {
            cancelTask(context, task.id)
            val app = context.applicationContext
            val notificationsEnabled =
                Repository(AppDatabase.get(app), app).settings(userId).notifOn
            if (task.done || !notificationsEnabled) return@withContext
            val trigger = task.dueAt - task.remindMin * 60_000L
            if (trigger <= System.currentTimeMillis()) return@withContext
            manager(app).setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, trigger,
                pendingTask(app, ACTION_TASK_REMIND, REQ_TASK_BASE + task.id, userId, task.id)
            )
        }

    fun cancelTask(context: Context, taskId: Int) {
        manager(context).cancel(
            pendingTask(context, ACTION_TASK_REMIND, REQ_TASK_BASE + taskId, -1, taskId)
        )
    }

    fun scheduleAt(context: Context, userId: Int, cls: ClassEntity, day: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, day)
            set(Calendar.HOUR_OF_DAY, cls.startMin / 60)
            set(Calendar.MINUTE, cls.startMin % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, -cls.remindMin)
        }
        if (cal.timeInMillis <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 7)
        manager(context).setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, cal.timeInMillis,
            pending(context, ACTION_REMIND, REQ_BASE + cls.id * 10 + day, userId, cls.id, day)
        )
    }

    fun cancelClass(context: Context, classId: Int) {
        for (day in 1..7) {
            manager(context).cancel(
                pending(context, ACTION_REMIND, REQ_BASE + classId * 10 + day, -1, classId, day)
            )
        }
        manager(context).cancel(pending(context, ACTION_SNOOZE, REQ_SNOOZE + classId, -1, classId, 0))
    }

    suspend fun scheduleClass(context: Context, userId: Int, cls: ClassEntity) =
        withContext(Dispatchers.IO) {
            val repo = Repository(AppDatabase.get(context), context.applicationContext)
            val enabled = repo.settings(userId).notifOn
            cancelClass(context, cls.id)
            if (enabled) cls.days.forEach { day -> scheduleAt(context, userId, cls, day) }
        }

    suspend fun rescheduleAll(context: Context, userId: Int) = withContext(Dispatchers.IO) {
        val app = context.applicationContext
        val repo = Repository(AppDatabase.get(app), app)
        val settings = repo.settings(userId)
        for (cls in repo.classes(userId)) {
            cancelClass(app, cls.id)
            if (settings.notifOn) cls.days.forEach { day -> scheduleAt(app, userId, cls, day) }
        }
        for (task in repo.tasks(userId)) {
            if (settings.notifOn) scheduleTask(app, userId, task) else cancelTask(app, task.id)
        }
    }

    suspend fun cancelAllForUser(context: Context, userId: Int) = withContext(Dispatchers.IO) {
        val app = context.applicationContext
        val repo = Repository(AppDatabase.get(app), app)
        for (cls in repo.classes(userId)) cancelClass(app, cls.id)
        for (task in repo.tasks(userId)) cancelTask(app, task.id)
    }

    fun scheduleSnooze(context: Context, userId: Int, cls: ClassEntity, day: Int) {
        val time = System.currentTimeMillis() + 10 * 60 * 1000L
        manager(context).setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, time,
            pending(context, ACTION_SNOOZE, REQ_SNOOZE + cls.id, userId, cls.id, day)
        )
    }

    private fun channelForSound(sound: String, vibrate: Boolean): String {
        val silent = sound == "silent"
        return when {
            silent && vibrate -> SILENT_VIBRATE_CHANNEL
            silent -> SILENT_CHANNEL
            vibrate -> DEFAULT_SOUND_VIBRATE_CHANNEL
            else -> DEFAULT_SOUND_CHANNEL
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            listOf(
                ChannelSpec(DEFAULT_SOUND_CHANNEL, "Class reminders · Default sound", true, false),
                ChannelSpec(DEFAULT_SOUND_VIBRATE_CHANNEL, "Class reminders · Default sound + vibrate", true, true),
                ChannelSpec(SILENT_CHANNEL, "Class reminders · Silent", false, false),
                ChannelSpec(SILENT_VIBRATE_CHANNEL, "Class reminders · Vibrate only", false, true)
            ).forEach { spec ->
                if (manager.getNotificationChannel(spec.id) == null) {
                    manager.createNotificationChannel(
                        NotificationChannel(spec.id, spec.name, NotificationManager.IMPORTANCE_HIGH).apply {
                            description = "Reminders before your classes start"
                            enableVibration(spec.withVibration)
                            if (spec.withVibration) vibrationPattern = VIBRATION_PATTERN
                            enableLights(true)
                            setSound(
                                if (spec.withSound) RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) else null,
                                if (spec.withSound) AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                    .build() else null
                            )
                        }
                    )
                }
            }
        }
    }

    fun post(context: Context, cls: ClassEntity, sound: String = "default") {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return
        val open = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, 5000 + cls.id, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val text = "Starts at ${fmtTime(cls.startMin)} · ${cls.room.ifBlank { "TBA" }}"
        val notification = NotificationCompat.Builder(context, channelForSound(sound, vibrateEnabled(context)))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(cls.subject)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .apply {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                    setSound(if (sound == "silent") null else RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                }
            }
            .build()
        NotificationManagerCompat.from(context).notify(1000 + cls.id, notification)
    }

    fun postTask(context: Context, task: TaskEntity, sound: String = "default") {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return
        val open = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, 7000 + task.id, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val dueDate = SimpleDateFormat("EEE, MMM d 'at' h:mm a", Locale.getDefault())
            .format(Date(task.dueAt))
        val meta = listOf(task.kind, task.subject)
            .filter { it.isNotBlank() && !it.equals("Task", ignoreCase = true) }
            .joinToString(" · ")
        val text = buildString {
            append("Due ").append(dueDate)
            if (meta.isNotBlank()) append(" · ").append(meta)
        }
        val notification = NotificationCompat.Builder(context, channelForSound(sound, vibrateEnabled(context)))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("${task.kind.ifBlank { "Task" }}: ${task.title}")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .apply {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                    setSound(if (sound == "silent") null else RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                }
            }
            .build()
        NotificationManagerCompat.from(context).notify(2000 + task.id, notification)
    }

    fun vibrateEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_VIBRATE_ON, true)

    fun vibrate(context: Context) {
        if (!vibrateEnabled(context)) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                    ?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(VIBRATION_PATTERN, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(VIBRATION_PATTERN, -1)
            }
        } catch (e: Exception) {
            // Some devices do not expose a vibrator; reminders still show normally.
        }
    }
}
