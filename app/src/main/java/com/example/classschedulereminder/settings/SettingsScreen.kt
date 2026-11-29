package com.example.classschedulereminder.settings
import androidx.compose.ui.tooling.preview.Preview
import com.example.classschedulereminder.ui.preview.previewRepository
import com.example.classschedulereminder.ui.preview.PreviewUser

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButtonimport androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.classschedulereminder.share.*
import com.example.classschedulereminder.notifications.*

@Composable
internal fun SettingsScreen(
    repo: Repository,
    userId: Int,
    user: UserAccount?,
    onTabChange: (Int) -> Unit,
    onThemeChange: (Int) -> Unit,
    onProfile: () -> Unit,
    onShare: () -> Unit,
    onLogout: () -> Unit,    refreshKey: Int
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme
    var notif by remember { mutableStateOf(true) }
    var defaultRemind by remember { mutableIntStateOf(15) }
    var vibrate by remember { mutableStateOf(true) }
    var theme by remember { mutableIntStateOf(0) }
    var quietHoursOn by remember { mutableStateOf(false) }    var quietStartMin by remember { mutableIntStateOf(22 * 60) }    var quietEndMin by remember { mutableIntStateOf(7 * 60) }    var notificationSound by remember { mutableStateOf("default") }    var noClassDates by remember { mutableStateOf<List<NoClassDate>>(emptyList()) }    var selectedNoClassDate by rememberSaveable { mutableStateOf("") }    var noClassReason by rememberSaveable { mutableStateOf("Holiday") }
    LaunchedEffect(userId, refreshKey) {
        val s = repo.settings(userId)
        notif = s.notifOn
        defaultRemind = s.defaultRemind
        vibrate = repo.vibrateOn()
        theme = s.theme
        quietHoursOn = s.quietHoursOn        quietStartMin = s.quietStartMin        quietEndMin = s.quietEndMin        notificationSound = s.notificationSound        noClassDates = repo.noClassDates(userId)    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 110.dp)
    ) {
        item {
            Text("Settings", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground)
            Spacer(Modifier.height(20.dp))
        }
        item {
            CardBox(modifier = Modifier.clickable { onProfile() }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(user?.name.orEmpty(), 52.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            user?.name?.ifBlank { "Set up your profile" } ?: "Set up your profile",
                            fontWeight = FontWeight.Bold, color = scheme.onSurface
                        )
                        val detail = listOfNotNull(
                            user?.program?.ifBlank { null }, user?.school?.ifBlank { null }
                        ).joinToString(" · ").ifBlank { user?.email.orEmpty() }
                        Text(detail, color = scheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open profile", tint = scheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        item {
            CardBox(modifier = Modifier.clickable { onShare() }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = scheme.onSurface)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Share with friends", fontWeight = FontWeight.Bold, color = scheme.onSurface)                        Text("Share your schedule or add a friend", color = scheme.onSurfaceVariant, fontSize = 13.sp)                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open share", tint = scheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        item {
            CardBox {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = "Reminders", tint = scheme.onSurface)
                    Spacer(Modifier.width(14.dp))
                    Text("Class reminders", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = scheme.onSurface)
                    Switch(checked = notif, onCheckedChange = {
                        notif = it
                        scope.launch {
                            repo.setNotifOn(userId, it)
                            if (it) Alarms.rescheduleAll(context, userId) else Alarms.cancelAllForUser(context, userId)
                        }
                    })
                }
                Spacer(Modifier.height(14.dp))
                Text("Default reminder", color = scheme.onSurfaceVariant, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RemindOptions.forEach { value ->
                        Pill("$value min", defaultRemind == value, {
                            defaultRemind = value
                            scope.launch {
                                repo.setDefaultRemind(userId, value)
                                Alarms.rescheduleAll(context, userId)
                            }
                        }, Modifier.weight(1f), dense = true)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Vibrate", fontWeight = FontWeight.Bold, color = scheme.onSurface)
                        Text(
                            "Phone vibrates when a reminder arrives",
                            color = scheme.onSurfaceVariant, fontSize = 12.sp
                        )
                    }
                    Switch(checked = vibrate, onCheckedChange = {
                        vibrate = it
                        repo.setVibrateOn(it)
                        if (it) Alarms.vibrate(context)
                    })
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        item {            CardBox {                Text("No-class dates", fontWeight = FontWeight.Bold, color = scheme.onSurface)                Text("Reminders are skipped on dates you mark here.", color = scheme.onSurfaceVariant, fontSize = 12.sp)                Spacer(Modifier.height(10.dp))                OutlinedButton(onClick = {                    val today = Calendar.getInstance()                    DatePickerDialog(context, { _, year, month, day ->                        selectedNoClassDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)                    }, today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH)).show()                }, modifier = Modifier.fillMaxWidth()) {                    Icon(Icons.Default.DateRange, contentDescription = null)                    Spacer(Modifier.width(8.dp))                    Text(if (selectedNoClassDate.isBlank()) "Choose a date" else selectedNoClassDate)                }                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {                    listOf("Holiday", "Cancelled class").forEach { reason ->                        Pill(reason, noClassReason == reason, { noClassReason = reason }, Modifier.weight(1f), dense = true)                    }                }                Spacer(Modifier.height(8.dp))                Button(                    onClick = {                        val date = selectedNoClassDate                        if (date.isNotBlank()) scope.launch {                            repo.saveNoClassDate(userId, date, noClassReason)                            noClassDates = repo.noClassDates(userId)                            selectedNoClassDate = ""                        }                    }, enabled = selectedNoClassDate.isNotBlank(), modifier = Modifier.fillMaxWidth()                ) { Text("Save no-class date") }                noClassDates.forEach { entry ->                    Row(verticalAlignment = Alignment.CenterVertically) {                        Column(Modifier.weight(1f)) {                            Text(entry.date, color = scheme.onSurface, fontWeight = FontWeight.Medium)                            Text(entry.reason, color = scheme.onSurfaceVariant, fontSize = 12.sp)                        }                        IconButton(onClick = { scope.launch {                            repo.deleteNoClassDate(userId, entry.date)                            noClassDates = repo.noClassDates(userId)                        } }) { Icon(Icons.Default.Delete, contentDescription = "Remove ${entry.date}", tint = scheme.error) }                    }                }            }            Spacer(Modifier.height(14.dp))        }        item {            CardBox {                Text("Quiet hours", fontWeight = FontWeight.Bold, color = scheme.onSurface)                Text(                    "Mute class and task alerts during these hours",                    color = scheme.onSurfaceVariant, fontSize = 12.sp                )                Row(verticalAlignment = Alignment.CenterVertically) {                    Text("Enable quiet hours", modifier = Modifier.weight(1f), color = scheme.onSurface)                    Switch(                        checked = quietHoursOn,                        onCheckedChange = { enabled ->                            quietHoursOn = enabled                            scope.launch { repo.setQuietHours(userId, enabled, quietStartMin, quietEndMin) }                        }                    )                }                if (quietHoursOn) {                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {                        OutlinedButton(                            onClick = {                                TimePickerDialog(context, { _, hour, minute ->                                    quietStartMin = hour * 60 + minute                                    scope.launch { repo.setQuietHours(userId, true, quietStartMin, quietEndMin) }                                }, quietStartMin / 60, quietStartMin % 60, false).show()                            }, modifier = Modifier.weight(1f)                        ) { Text("Start: ${fmtTime(quietStartMin)}") }                        OutlinedButton(                            onClick = {                                TimePickerDialog(context, { _, hour, minute ->                                    quietEndMin = hour * 60 + minute                                    scope.launch { repo.setQuietHours(userId, true, quietStartMin, quietEndMin) }                                }, quietEndMin / 60, quietEndMin % 60, false).show()                            }, modifier = Modifier.weight(1f)                        ) { Text("End: ${fmtTime(quietEndMin)}") }                    }                }                Spacer(Modifier.height(14.dp))                Text("Notification sound", fontWeight = FontWeight.Bold, color = scheme.onSurface)                Spacer(Modifier.height(8.dp))                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {                    listOf("default" to "Default", "silent" to "Silent").forEach { (value, label) ->                        Pill(label, notificationSound == value, {                            notificationSound = value                            scope.launch { repo.setNotificationSound(userId, value) }                        }, Modifier.weight(1f), dense = true)                    }                }            }            Spacer(Modifier.height(14.dp))        }        item {
            CardBox {
                Text("Appearance", fontWeight = FontWeight.Bold, color = scheme.onSurface)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("System" to 0, "Light" to 1, "Dark" to 2).forEach { (label, value) ->
                        Pill(label, theme == value, {
                            theme = value
                            onThemeChange(value)
                            scope.launch { repo.setTheme(userId, value) }
                        }, Modifier.weight(1f), dense = true)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        item {            OutlinedButton(                onClick = onLogout,                modifier = Modifier.fillMaxWidth().height(48.dp)            ) {                Text("Log out", color = scheme.error)            }        }    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Settings")
@Composable
private fun SettingsScreenPreview() {
    CRTheme(0) {
        SettingsScreen(
            repo = previewRepository(),
            userId = 1,
            user = PreviewUser,
            onTabChange = {},
            onThemeChange = {},
            onProfile = {},
            onShare = {},
            onLogout = {},            refreshKey = 0
        )
    }
}
