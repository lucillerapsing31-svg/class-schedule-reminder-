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

internal class AppDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, 1) {

    companion object {
        @Volatile
        private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: AppDatabase(context.applicationContext ?: context).also { instance = it }
        }
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.execSQL("PRAGMA foreign_keys=ON")
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        db.execSQL("""CREATE TABLE IF NOT EXISTS no_class_dates(
            user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
            date TEXT NOT NULL, reason TEXT NOT NULL CHECK(reason IN ('Holiday','Cancelled class')),
            PRIMARY KEY(user_id, date))""")
        // Lightweight migration: older installs created tasks without task_type.
        if (!hasColumn(db, "tasks", "task_type")) {
            db.execSQL("ALTER TABLE tasks ADD COLUMN task_type TEXT NOT NULL DEFAULT 'Task'")
            db.execSQL("UPDATE tasks SET task_type = 'Exam' WHERE is_exam = 1")
        }
        // Task deadline reminders: how many minutes before the due time.
        if (!hasColumn(db, "tasks", "remind_min")) {
            db.execSQL("ALTER TABLE tasks ADD COLUMN remind_min INTEGER NOT NULL DEFAULT 1440")
        }
        if (!hasColumn(db, "settings", "quiet_hours_on")) {
            db.execSQL("ALTER TABLE settings ADD COLUMN quiet_hours_on INTEGER NOT NULL DEFAULT 0")
        }
        if (!hasColumn(db, "settings", "quiet_start_min")) {
            db.execSQL("ALTER TABLE settings ADD COLUMN quiet_start_min INTEGER NOT NULL DEFAULT 1320")
        }
        if (!hasColumn(db, "settings", "quiet_end_min")) {
            db.execSQL("ALTER TABLE settings ADD COLUMN quiet_end_min INTEGER NOT NULL DEFAULT 420")
        }
        if (!hasColumn(db, "settings", "notification_sound")) {
            db.execSQL("ALTER TABLE settings ADD COLUMN notification_sound TEXT NOT NULL DEFAULT 'default'")
        }
        if (!hasColumn(db, "settings", "first_day_of_week")) {
            db.execSQL("ALTER TABLE settings ADD COLUMN first_day_of_week INTEGER NOT NULL DEFAULT 2")
        }
        // Attendance tracking was removed from the app; drop the old table.
        db.execSQL("DROP TABLE IF EXISTS attendance")
    }

    private fun hasColumn(db: SQLiteDatabase, table: String, column: String): Boolean {
        db.rawQuery("PRAGMA table_info($table)", null).use { c ->
            val nameIndex = c.getColumnIndex("name")
            while (c.moveToNext()) {
                if (nameIndex >= 0 && c.getString(nameIndex).equals(column, ignoreCase = true)) return true
            }
        }
        return false
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE users(
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL, email TEXT NOT NULL UNIQUE,
  salt TEXT NOT NULL, pw_hash TEXT NOT NULL,
  program TEXT NOT NULL DEFAULT '', school TEXT NOT NULL DEFAULT '',
  created_at INTEGER NOT NULL);"""
        )
        db.execSQL(
            """CREATE TABLE settings(
  user_id INTEGER PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
  default_remind INTEGER NOT NULL DEFAULT 15, notif_on INTEGER NOT NULL DEFAULT 1,
  theme INTEGER NOT NULL DEFAULT 0, rain_on INTEGER NOT NULL DEFAULT 0,
  city TEXT NOT NULL DEFAULT '', lat REAL NOT NULL DEFAULT 0, lon REAL NOT NULL DEFAULT 0,
  quiet_hours_on INTEGER NOT NULL DEFAULT 0, quiet_start_min INTEGER NOT NULL DEFAULT 1320,
  quiet_end_min INTEGER NOT NULL DEFAULT 420, notification_sound TEXT NOT NULL DEFAULT 'default',
  first_day_of_week INTEGER NOT NULL DEFAULT 2);"""
        )
        db.execSQL(
            """CREATE TABLE classes(
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  subject TEXT NOT NULL, instructor TEXT NOT NULL DEFAULT '', room TEXT NOT NULL DEFAULT '',
  color INTEGER NOT NULL DEFAULT 0, start_min INTEGER NOT NULL, end_min INTEGER NOT NULL,
  remind_min INTEGER NOT NULL DEFAULT 15, created_at INTEGER NOT NULL,
  CHECK(end_min > start_min));"""
        )
        db.execSQL(
            """CREATE TABLE class_days(
  class_id INTEGER NOT NULL REFERENCES classes(id) ON DELETE CASCADE,
  day INTEGER NOT NULL CHECK(day BETWEEN 1 AND 7),
  PRIMARY KEY(class_id, day));"""
        )
        db.execSQL(
            """CREATE TABLE tasks(
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  title TEXT NOT NULL, subject TEXT NOT NULL DEFAULT '', due_at INTEGER NOT NULL,
  is_exam INTEGER NOT NULL DEFAULT 0, done INTEGER NOT NULL DEFAULT 0, created_at INTEGER NOT NULL,
  task_type TEXT NOT NULL DEFAULT 'Task', remind_min INTEGER NOT NULL DEFAULT 1440);"""
        )
        db.execSQL(
            """CREATE TABLE friends(
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  name TEXT NOT NULL, imported_at INTEGER NOT NULL, UNIQUE(user_id, name));"""
        )
        db.execSQL(
            """CREATE TABLE friend_classes(
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  friend_id INTEGER NOT NULL REFERENCES friends(id) ON DELETE CASCADE,
  subject TEXT NOT NULL, room TEXT NOT NULL DEFAULT '', color INTEGER NOT NULL DEFAULT 0,
  days TEXT NOT NULL, start_min INTEGER NOT NULL, end_min INTEGER NOT NULL);"""
        )
        db.execSQL("CREATE INDEX idx_classes_user ON classes(user_id);")
        db.execSQL("CREATE INDEX idx_tasks_user_due ON tasks(user_id, due_at);")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS friend_classes;")
        db.execSQL("DROP TABLE IF EXISTS friends;")
        db.execSQL("DROP TABLE IF EXISTS attendance;")
        db.execSQL("DROP TABLE IF EXISTS tasks;")
        db.execSQL("DROP TABLE IF EXISTS class_days;")
        db.execSQL("DROP TABLE IF EXISTS classes;")
        db.execSQL("DROP TABLE IF EXISTS settings;")
        db.execSQL("DROP TABLE IF EXISTS users;")
        onCreate(db)
    }
}
