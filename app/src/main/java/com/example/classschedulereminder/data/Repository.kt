package com.example.classschedulereminder.data

import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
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
import com.example.classschedulereminder.ui.theme.*
import com.example.classschedulereminder.ui.components.*
import com.example.classschedulereminder.auth.*
import com.example.classschedulereminder.home.*
import com.example.classschedulereminder.classes.*
import com.example.classschedulereminder.tasks.*
import com.example.classschedulereminder.smart.*
import com.example.classschedulereminder.settings.*
import com.example.classschedulereminder.share.*
import com.example.classschedulereminder.notifications.*

internal class Repository(
    private val helper: AppDatabase,
    private val appContext: Context
) {
    private val prefs: SharedPreferences by lazy {
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun sessionUserId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun setSession(userId: Int) = prefs.edit().putInt(KEY_USER_ID, userId).apply()
    fun clearSession() = prefs.edit().remove(KEY_USER_ID).apply()

    fun vibrateOn(): Boolean = prefs.getBoolean(KEY_VIBRATE_ON, true)
    fun setVibrateOn(on: Boolean) = prefs.edit().putBoolean(KEY_VIBRATE_ON, on).apply()

    suspend fun accountCount(): Int = withContext(Dispatchers.IO) {
        helper.readableDatabase.rawQuery("SELECT COUNT(*) FROM users", null).use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    suspend fun userById(id: Int): UserAccount? = withContext(Dispatchers.IO) {
        helper.readableDatabase.rawQuery("SELECT * FROM users WHERE id = ?", arrayOf(id.toString())).use {
            if (it.moveToFirst()) userFrom(it) else null
        }
    }

    suspend fun userByEmail(email: String): UserAccount? = withContext(Dispatchers.IO) {
        helper.readableDatabase.rawQuery(
            "SELECT * FROM users WHERE email = ?", arrayOf(email.trim().lowercase(Locale.US))
        ).use { if (it.moveToFirst()) userFrom(it) else null }
    }

    private fun userFrom(c: Cursor) = UserAccount(
        id = c.integer("id"), name = c.str("name"), email = c.str("email"),
        program = c.str("program"), school = c.str("school")
    )

    suspend fun createUser(name: String, email: String, password: String): Long? =
        withContext(Dispatchers.IO) {
            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val db = helper.writableDatabase
            db.beginTransaction()
            try {
                val values = ContentValues().apply {
                    put("name", name.trim())
                    put("email", email.trim().lowercase(Locale.US))
                    put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                    put("pw_hash", pbkdf2(password, salt))
                    put("created_at", System.currentTimeMillis())
                }
                val id = db.insert("users", null, values)
                if (id < 0) return@withContext null
                db.insert("settings", null, ContentValues().apply { put("user_id", id) })
                db.setTransactionSuccessful()
                id
            } catch (e: SQLiteConstraintException) {
                null
            } finally {
                db.endTransaction()
            }
        }

    suspend fun verifyLogin(email: String, password: String): UserAccount? =
        withContext(Dispatchers.IO) {
            helper.readableDatabase.rawQuery(
                "SELECT * FROM users WHERE email = ?", arrayOf(email.trim().lowercase(Locale.US))
            ).use { c ->
                if (!c.moveToFirst()) null else {
                    val salt = Base64.decode(c.str("salt"), Base64.NO_WRAP)
                    val actual = pbkdf2(password, salt)
                    val expected = c.str("pw_hash")
                    if (MessageDigest.isEqual(
                            expected.toByteArray(Charsets.UTF_8),
                            actual.toByteArray(Charsets.UTF_8)
                        )
                    ) userFrom(c) else null
                }
            }
        }

    suspend fun updateProfile(
        userId: Int, name: String, email: String, program: String, school: String
    ): Boolean = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        val normalized = email.trim().lowercase(Locale.US)
        val taken = db.rawQuery(
            "SELECT 1 FROM users WHERE email = ? AND id <> ?",
            arrayOf(normalized, userId.toString())
        ).use { it.moveToFirst() }
        if (taken) return@withContext false
        try {
            db.update("users", ContentValues().apply {
                put("name", name.trim())
                put("email", normalized)
                put("program", program.trim())
                put("school", school.trim())
            }, "id = ?", arrayOf(userId.toString())) > 0
        } catch (e: SQLiteConstraintException) {
            false
        }
    }

    suspend fun changePassword(
        userId: Int, currentPassword: String, newPassword: String
    ): Boolean = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        val stored = db.rawQuery(
            "SELECT salt, pw_hash FROM users WHERE id = ?", arrayOf(userId.toString())
        ).use { c ->
            if (!c.moveToFirst()) return@withContext false
            c.str("salt") to c.str("pw_hash")
        }
        val salt = Base64.decode(stored.first, Base64.NO_WRAP)
        val actual = pbkdf2(currentPassword, salt)
        if (!MessageDigest.isEqual(
                stored.second.toByteArray(Charsets.UTF_8),
                actual.toByteArray(Charsets.UTF_8)
            )
        ) return@withContext false
        try {
            val newSalt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            db.update("users", ContentValues().apply {
                put("salt", Base64.encodeToString(newSalt, Base64.NO_WRAP))
                put("pw_hash", pbkdf2(newPassword, newSalt))
            }, "id = ?", arrayOf(userId.toString())) > 0
        } catch (e: Exception) {
            false
        }
    }

    suspend fun settings(userId: Int): SettingsEntity = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        db.execSQL("INSERT OR IGNORE INTO settings(user_id) VALUES(?)", arrayOf(userId.toString()))
        db.rawQuery("SELECT * FROM settings WHERE user_id = ?", arrayOf(userId.toString())).use { c ->
            if (c.moveToFirst()) SettingsEntity(
                defaultRemind = c.integer("default_remind"),
                notifOn = c.integer("notif_on") == 1,
                theme = c.integer("theme"),
                quietHoursOn = c.integer("quiet_hours_on") == 1,
                quietStartMin = c.integer("quiet_start_min"),
                quietEndMin = c.integer("quiet_end_min"),
                notificationSound = c.str("notification_sound"),
                firstDayOfWeek = c.integer("first_day_of_week")
            ) else SettingsEntity(15, true, 0)
        }
    }

    suspend fun noClassDates(userId: Int): List<NoClassDate> = withContext(Dispatchers.IO) {
        val result = mutableListOf<NoClassDate>()
        helper.readableDatabase.rawQuery(
            "SELECT date, reason FROM no_class_dates WHERE user_id = ? ORDER BY date",
            arrayOf(userId.toString())
        ).use { c -> while (c.moveToNext()) result.add(NoClassDate(c.str("date"), c.str("reason"))) }
        result
    }

    suspend fun noClassesOn(userId: Int, date: String): Boolean = withContext(Dispatchers.IO) {
        helper.readableDatabase.rawQuery(
            "SELECT 1 FROM no_class_dates WHERE user_id = ? AND date = ?",
            arrayOf(userId.toString(), date)
        ).use { it.moveToFirst() }
    }

    suspend fun saveNoClassDate(userId: Int, date: String, reason: String) = withContext(Dispatchers.IO) {
        helper.writableDatabase.insertWithOnConflict(
            "no_class_dates", null,
            ContentValues().apply { put("user_id", userId); put("date", date); put("reason", reason) },
            SQLiteDatabase.CONFLICT_REPLACE
        )
        Unit
    }

    suspend fun deleteNoClassDate(userId: Int, date: String) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("no_class_dates", "user_id = ? AND date = ?", arrayOf(userId.toString(), date))
        Unit
    }

    suspend fun setDefaultRemind(userId: Int, minutes: Int) = withContext(Dispatchers.IO) {
        helper.writableDatabase.execSQL(
            "UPDATE settings SET default_remind = ? WHERE user_id = ?",
            arrayOf(minutes.toString(), userId.toString())
        )
        Unit
    }

    suspend fun setNotifOn(userId: Int, on: Boolean) = withContext(Dispatchers.IO) {
        helper.writableDatabase.execSQL(
            "UPDATE settings SET notif_on = ? WHERE user_id = ?",
            arrayOf(if (on) "1" else "0", userId.toString())
        )
        Unit
    }

    suspend fun setTheme(userId: Int, theme: Int) = withContext(Dispatchers.IO) {
        helper.writableDatabase.execSQL(
            "UPDATE settings SET theme = ? WHERE user_id = ?",
            arrayOf(theme.toString(), userId.toString())
        )
        Unit
    }

    suspend fun setQuietHours(userId: Int, enabled: Boolean, startMin: Int, endMin: Int) = withContext(Dispatchers.IO) {
        helper.writableDatabase.execSQL(
            "UPDATE settings SET quiet_hours_on = ?, quiet_start_min = ?, quiet_end_min = ? WHERE user_id = ?",
            arrayOf(if (enabled) "1" else "0", startMin.toString(), endMin.toString(), userId.toString())
        )
        Unit
    }

    suspend fun setNotificationSound(userId: Int, sound: String) = withContext(Dispatchers.IO) {
        helper.writableDatabase.execSQL(
            "UPDATE settings SET notification_sound = ? WHERE user_id = ?",
            arrayOf(if (sound == "silent") "silent" else "default", userId.toString())
        )
        Unit
    }

    suspend fun setFirstDayOfWeek(userId: Int, day: Int) = withContext(Dispatchers.IO) {
        helper.writableDatabase.execSQL(
            "UPDATE settings SET first_day_of_week = ? WHERE user_id = ?",
            arrayOf(day.toString(), userId.toString())
        )
        Unit
    }

    private fun classFrom(c: Cursor, days: List<Int>) = ClassEntity(
        id = c.integer("id"), userId = c.integer("user_id"), subject = c.str("subject"),
        instructor = c.str("instructor"), room = c.str("room"), color = c.integer("color"),
        startMin = c.integer("start_min"), endMin = c.integer("end_min"),
        remindMin = c.integer("remind_min"), createdAt = c.lng("created_at"), days = days
    )

    private fun daysFor(db: SQLiteDatabase, classId: Int): List<Int> =
        db.rawQuery(
            "SELECT day FROM class_days WHERE class_id = ? ORDER BY day",
            arrayOf(classId.toString())
        ).use { c ->
            val result = mutableListOf<Int>()
            while (c.moveToNext()) result.add(c.integer("day"))
            result
        }

    suspend fun classes(userId: Int): List<ClassEntity> = withContext(Dispatchers.IO) {
        val db = helper.readableDatabase
        val result = mutableListOf<ClassEntity>()
        db.rawQuery(
            "SELECT * FROM classes WHERE user_id = ? ORDER BY start_min, subject",
            arrayOf(userId.toString())
        ).use { c ->
            while (c.moveToNext()) result.add(classFrom(c, daysFor(db, c.integer("id"))))
        }
        result
    }

    suspend fun classById(id: Int): ClassEntity? = withContext(Dispatchers.IO) {
        val db = helper.readableDatabase
        db.rawQuery("SELECT * FROM classes WHERE id = ?", arrayOf(id.toString())).use { c ->
            if (c.moveToFirst()) classFrom(c, daysFor(db, id)) else null
        }
    }

    suspend fun saveClass(userId: Int, draft: ClassDraft, existingId: Int?): Long =
        withContext(Dispatchers.IO) {
            val db = helper.writableDatabase
            db.beginTransaction()
            try {
                val values = ContentValues().apply {
                    put("user_id", userId)
                    put("subject", draft.subject.trim())
                    put("instructor", draft.instructor.trim())
                    put("room", draft.room.trim())
                    put("color", draft.color.coerceIn(0, 4))
                    put("start_min", draft.startMin)
                    put("end_min", draft.endMin)
                    put("remind_min", draft.remindMin)
                    put("created_at", System.currentTimeMillis())
                }
                val id: Long
                if (existingId == null) {
                    id = db.insert("classes", null, values)
                    db.delete("class_days", "class_id = ?", arrayOf(id.toString()))
                } else {
                    id = existingId.toLong()
                    values.remove("created_at")
                    db.update("classes", values, "id = ? AND user_id = ?",
                        arrayOf(existingId.toString(), userId.toString()))
                    db.delete("class_days", "class_id = ?", arrayOf(existingId.toString()))
                }
                for (d in draft.days.distinct().sorted()) {
                    db.insert("class_days", null, ContentValues().apply {
                        put("class_id", id)
                        put("day", d)
                    })
                }
                db.setTransactionSuccessful()
                id
            } finally {
                db.endTransaction()
            }
        }

    suspend fun deleteClass(id: Int) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("class_days", "class_id = ?", arrayOf(id.toString()))
        helper.writableDatabase.delete("classes", "id = ?", arrayOf(id.toString()))
        Unit
    }

    private fun taskFrom(c: Cursor) = TaskEntity(
        id = c.integer("id"), title = c.str("title"), subject = c.str("subject"),
        dueAt = c.lng("due_at"),
        kind = c.str("task_type").ifBlank {
            if (c.integer("is_exam") == 1) "Exam" else "Task"
        },
        done = c.integer("done") == 1,
        remindMin = c.integer("remind_min")
    )

    suspend fun taskById(id: Int): TaskEntity? = withContext(Dispatchers.IO) {
        helper.readableDatabase.rawQuery(
            "SELECT * FROM tasks WHERE id = ?", arrayOf(id.toString())
        ).use { if (it.moveToFirst()) taskFrom(it) else null }
    }

    suspend fun tasks(userId: Int): List<TaskEntity> = withContext(Dispatchers.IO) {
        val result = mutableListOf<TaskEntity>()
        helper.readableDatabase.rawQuery(
            "SELECT * FROM tasks WHERE user_id = ?", arrayOf(userId.toString())
        ).use { c -> while (c.moveToNext()) result.add(taskFrom(c)) }
        result
    }

    suspend fun insertTask(
        userId: Int, title: String, subject: String, dueAt: Long,
        kind: String = "Task", remindMin: Int = 1440
    ): Int =
        withContext(Dispatchers.IO) {
            val id = helper.writableDatabase.insert("tasks", null, ContentValues().apply {
                put("user_id", userId)
                put("title", title.trim())
                put("subject", subject.trim())
                put("due_at", dueAt)
                put("task_type", kind.ifBlank { "Task" })
                put("is_exam", if (kind.equals("Exam", ignoreCase = true)) 1 else 0)
                put("done", 0)
                put("created_at", System.currentTimeMillis())
                put("remind_min", remindMin)
            })
            id.toInt()
        }

    suspend fun updateTask(
        userId: Int, id: Int, title: String, subject: String, dueAt: Long,
        kind: String, remindMin: Int
    ): Boolean = withContext(Dispatchers.IO) {
        helper.writableDatabase.update("tasks", ContentValues().apply {
            put("title", title.trim())
            put("subject", subject.trim())
            put("due_at", dueAt)
            put("task_type", kind.ifBlank { "Task" })
            put("is_exam", if (kind.equals("Exam", ignoreCase = true)) 1 else 0)
            put("remind_min", remindMin)
        }, "id = ? AND user_id = ?", arrayOf(id.toString(), userId.toString())) > 0
    }

    suspend fun setTaskDone(id: Int, done: Boolean) = withContext(Dispatchers.IO) {
        helper.writableDatabase.update("tasks", ContentValues().apply {
            put("done", if (done) 1 else 0)
        }, "id = ?", arrayOf(id.toString()))
        Unit
    }

    suspend fun deleteTask(id: Int) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("tasks", "id = ?", arrayOf(id.toString()))
        Unit
    }

    suspend fun friends(userId: Int): List<FriendEntity> = withContext(Dispatchers.IO) {
        val db = helper.readableDatabase
        val result = mutableListOf<FriendEntity>()
        db.rawQuery(
            "SELECT * FROM friends WHERE user_id = ? ORDER BY name COLLATE NOCASE",
            arrayOf(userId.toString())
        ).use { fc ->
            while (fc.moveToNext()) {
                val fid = fc.integer("id")
                val classes = mutableListOf<FriendClass>()
                db.rawQuery(
                    "SELECT * FROM friend_classes WHERE friend_id = ? ORDER BY start_min",
                    arrayOf(fid.toString())
                ).use { cc ->
                    while (cc.moveToNext()) {
                        classes.add(FriendClass(
                            subject = cc.str("subject"), room = cc.str("room"), color = cc.integer("color"),
                            days = cc.str("days").mapNotNull { it.toString().toIntOrNull() }.filter { it in 1..7 },
                            startMin = cc.integer("start_min"), endMin = cc.integer("end_min")
                        ))
                    }
                }
                result.add(FriendEntity(fid, fc.str("name"), classes))
            }
        }
        result
    }

    suspend fun importFriend(userId: Int, snapshot: FriendSnapshot) = withContext(Dispatchers.IO) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            db.delete("friends", "user_id = ? AND name = ?",
                arrayOf(userId.toString(), snapshot.name.trim()))
            val fid = db.insert("friends", null, ContentValues().apply {
                put("user_id", userId)
                put("name", snapshot.name.trim())
                put("imported_at", System.currentTimeMillis())
            })
            for (cls in snapshot.classes) {
                db.insert("friend_classes", null, ContentValues().apply {
                    put("friend_id", fid)
                    put("subject", cls.subject)
                    put("room", cls.room)
                    put("color", cls.color.coerceIn(0, 4))
                    put("days", cls.days.distinct().sorted().joinToString(""))
                    put("start_min", cls.startMin)
                    put("end_min", cls.endMin)
                })
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    suspend fun deleteFriend(id: Int) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("friends", "id = ?", arrayOf(id.toString()))
        Unit
    }
}
