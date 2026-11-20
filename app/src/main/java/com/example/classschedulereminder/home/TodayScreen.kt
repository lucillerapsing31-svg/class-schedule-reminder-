package com.example.classschedulereminder.home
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
import com.example.classschedulereminder.classes.*
import com.example.classschedulereminder.tasks.*
import com.example.classschedulereminder.smart.*
import com.example.classschedulereminder.settings.*
import com.example.classschedulereminder.share.*
import com.example.classschedulereminder.notifications.*

@Composable
internal fun TodayScreen(
    repo: Repository,
    userId: Int,
    user: UserAccount?,
    refreshKey: Int,
    onRefresh: () -> Unit,
    onAddClass: () -> Unit,
    onEditClass: (Int) -> Unit,
    onProfile: () -> Unit,
    onTabChange: (Int) -> Unit,
    onDeleteClass: (Int) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var classes by remember { mutableStateOf<List<ClassEntity>>(emptyList()) }
    var attendance by remember { mutableStateOf<Map<String, Map<Int, Int>>>(emptyMap()) }
    var streak by remember { mutableIntStateOf(0) }

    LaunchedEffect(userId, refreshKey) {
        classes = repo.classes(userId)
        attendance = repo.allAttendance(userId)
        streak = repo.streak(userId)
    }

    val now = Calendar.getInstance()
    val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    val todayJava = now.get(Calendar.DAY_OF_WEEK)
    val sdf = remember { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()) }
    val todayList = classes.filter { it.days.contains(todayJava) }.sortedBy { it.startMin }
    val next = todayList.firstOrNull { it.endMin > nowMin }
    val ongoing = next != null && next.startMin <= nowMin
    val later = if (next == null) emptyList() else todayList.filter { it.startMin > next.startMin }
    val started = todayList.filter { it.startMin <= nowMin }
    val key = todayKey()

    fun setStatus(cls: ClassEntity, status: Int) {
        scope.launch {
            if (attendance[key]?.get(cls.id) == status) repo.clearAttendance(cls.id, key)
            else repo.setAttendance(cls.id, key, status)
            repo.streak(userId)
            withContext(Dispatchers.Main) { onRefresh() }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 110.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(sdf.format(now.time), color = scheme.onSurfaceVariant, fontSize = 14.sp)
                    Text("Today", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground)
                }
                Avatar(name = user?.name.orEmpty(), onClick = onProfile)
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(scheme.surface)
                        .clickable { onTabChange(4) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notification settings", tint = scheme.onSurface)
                }
            }
            Spacer(Modifier.height(16.dp))
            val (amberBg, amberText) = amberPair()
            Box(
                modifier = Modifier.clip(RoundedCornerShape(22.dp)).background(amberBg)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = "Streak", tint = amberText, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("$streak-day attendance streak", color = amberText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        item {
            when {
                classes.isEmpty() -> EmptyCard("No classes yet", "Tap + to add your first class.")
                todayList.isEmpty() -> EmptyCard("No classes today.", "Enjoy the day or add a class for another day.")
                next == null -> EmptyCard("You're done for today.", "All of today's classes have ended.")
                else -> {
                    val cls = next
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                            .background(scheme.primary).padding(20.dp)
                    ) {
                        Column {
                            val badge = if (ongoing) "ONGOING" else "NEXT UP · IN ${maxOf(0, cls.startMin - nowMin)} MIN"
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(16.dp))
                                        .background(scheme.onPrimary)
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(badge, color = scheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.weight(1f))
                                IconButton(
                                    onClick = { onDeleteClass(cls.id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete class",
                                        tint = scheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(cls.subject, color = scheme.onPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${fmtTime(cls.startMin)} - ${fmtTime(cls.endMin)}",
                                color = scheme.onPrimary, fontSize = 14.sp
                            )
                            Text(
                                listOf(cls.room.ifBlank { "Room TBA" }, cls.instructor.ifBlank { "Instructor TBA" })
                                    .joinToString(" · "),
                                color = scheme.onPrimary, fontSize = 14.sp
                            )
                            Spacer(Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (ongoing) {
                                    Button(
                                        onClick = { setStatus(cls, 1) },
                                        modifier = Modifier.weight(1f).height(44.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) { Text("Present") }
                                    OutlinedButton(
                                        onClick = { setStatus(cls, 2) },
                                        modifier = Modifier.weight(1f).height(44.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) { Text("Absent", color = scheme.onSurface) }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            val currentDay = if (cls.days.contains(todayJava)) todayJava
                                            else cls.days.firstOrNull() ?: todayJava
                                            Alarms.scheduleSnooze(context, userId, cls, currentDay)
                                            showToast(context, "Snoozed 10 minutes")
                                        },
                                        modifier = Modifier.weight(1f).height(44.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) { Text("Snooze 10 min", color = scheme.onPrimary) }
                                    Button(
                                        onClick = { onEditClass(cls.id) },
                                        modifier = Modifier.weight(1f).height(44.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) { Text("Edit") }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        if (later.isNotEmpty()) {
            item { SectionTitle("Later today"); Spacer(Modifier.height(10.dp)) }
            items(later, key = { it.id }) { cls ->
                ClassRow(
                    cls,
                    onClick = { onEditClass(cls.id) },
                    onDelete = { onDeleteClass(cls.id) },
                    attendanceStatus = attendance[key]?.get(cls.id),
                    onMarkAttendance = { status -> setStatus(cls, status) }
                )
                Spacer(Modifier.height(10.dp))
            }
        }

        if (started.isNotEmpty()) {
            item {
                Spacer(Modifier.height(12.dp))
                SectionTitle("Check attendance")
                Spacer(Modifier.height(10.dp))
            }
            items(started, key = { it.id }) { cls ->
                CardBox {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cls.subject, fontWeight = FontWeight.Bold, color = scheme.onSurface)
                            Text(
                                "${fmtTime(cls.startMin)} - ${fmtTime(cls.endMin)}",
                                color = scheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                        IconButton(
                            onClick = { onDeleteClass(cls.id) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete class",
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill("Present", attendance[key]?.get(cls.id) == 1, { setStatus(cls, 1) }, Modifier.weight(1f))
                        Pill("Absent", attendance[key]?.get(cls.id) == 2, { setStatus(cls, 2) }, Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Today")
@Composable
private fun TodayScreenPreview() {
    CRTheme(0) {
        TodayScreen(
            repo = previewRepository(),
            userId = 1,
            user = PreviewUser,
            refreshKey = 0,
            onRefresh = {},
            onAddClass = {},
            onEditClass = {},
            onProfile = {},
            onTabChange = {},
            onDeleteClass = {}
        )
    }
}
