package com.example.classschedulereminder.home
import androidx.compose.ui.tooling.preview.Preview
import com.example.classschedulereminder.ui.preview.previewRepository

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
import androidx.compose.foundation.layout.heightInimport androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.text.style.TextOverflow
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
internal fun WeekScreen(
    repo: Repository,
    userId: Int,
    refreshKey: Int,
    onAddClass: () -> Unit,
    onEditClass: (Int) -> Unit,
    onDeleteClass: (Int) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var classes by remember { mutableStateOf<List<ClassEntity>>(emptyList()) }
    var firstDayOfWeek by remember { mutableIntStateOf(Calendar.MONDAY) }    val today = remember { Calendar.getInstance() }
    val firstDayIndex = dayIndex(firstDayOfWeek)    val todayIndex = (dayIndex(today.get(Calendar.DAY_OF_WEEK)) - firstDayIndex + 7) % 7    var selectedDay by remember { mutableIntStateOf(todayIndex) }
    LaunchedEffect(userId, refreshKey) {        classes = repo.classes(userId)        firstDayOfWeek = repo.settings(userId).firstDayOfWeek        selectedDay = (dayIndex(today.get(Calendar.DAY_OF_WEEK)) - dayIndex(firstDayOfWeek) + 7) % 7    }
    val weekFmt = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    val dayFmt = remember { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()) }
    val weekStart = remember(today, firstDayOfWeek) {        (today.clone() as Calendar).apply {
            val offset = (dayIndex(get(Calendar.DAY_OF_WEEK)) - dayIndex(firstDayOfWeek) + 7) % 7            add(Calendar.DAY_OF_YEAR, -offset)            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val sunday = remember(weekStart) {        (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 6) }    }

    fun dayOf(index: Int): Calendar =
        (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, index) }    fun javaWeekDay(index: Int): Int = javaDayOf((index + firstDayIndex) % 7)
    fun durationText(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h == 0 -> "${m}m"
            m == 0 -> "${h}h"
            else -> "${h}h ${m}m"
        }
    }

    fun hoursText(hours: Float): String = when {
        hours <= 0f -> ""
        hours == hours.toInt().toFloat() -> "${hours.toInt()}h"
        else -> String.format(Locale.getDefault(), "%.1fh", hours)
    }

    val hoursPerDay = (0..6).map { index ->
        classes.filter { it.days.contains(javaWeekDay(index)) }            .sumOf { it.endMin - it.startMin } / 60f
    }
    val maxHours = maxOf(1f, hoursPerDay.maxOrNull() ?: 0f)
    val totalMinutes = classes.sumOf { (it.endMin - it.startMin) * it.days.size }
    val selectedClasses = classes
        .filter { it.days.contains(javaWeekDay(selectedDay)) }        .sortedBy { it.startMin }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            "${weekFmt.format(weekStart.time)} – ${weekFmt.format(sunday.time)}",            color = scheme.onSurfaceVariant, fontSize = 14.sp
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Week", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground)
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier.clip(RoundedCornerShape(16.dp))
                    .background(scheme.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    "${classes.size} classes",
                    color = scheme.onPrimaryContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(18.dp))

        CardBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Weekly load", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = scheme.onSurface)
                    Text(
                        "Tap a day to see its schedule",
                        color = scheme.onSurfaceVariant, fontSize = 12.sp
                    )
                }
                Text(
                    durationText(totalMinutes),
                    fontWeight = FontWeight.Bold, fontSize = 16.sp, color = scheme.primary
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {                hoursPerDay.forEachIndexed { index, hours ->
                    val selected = index == selectedDay
                    val isToday = index == todayIndex
                    val targetBarFraction = if (hours <= 0f) 0.06f                    else (hours / maxHours).coerceIn(0.08f, 1f)                    val barFraction by animateFloatAsState(                        targetValue = targetBarFraction,                        animationSpec = tween(durationMillis = 450),                        label = "weekly-load-$index"                    )                    Column(
                        modifier = Modifier.weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) scheme.primaryContainer.copy(alpha = 0.38f)                                else Color.Transparent
                            )
                            .clickable { selectedDay = index }
                            .padding(vertical = 8.dp, horizontal = 2.dp),                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            if (hours > 0f) hoursText(hours) else "–",                            color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,                            fontSize = 10.sp,                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal                        )
                        Box(                            modifier = Modifier.padding(top = 4.dp).width(28.dp).height(68.dp)                                .clip(RoundedCornerShape(14.dp))                                .background(scheme.surfaceVariant.copy(alpha = 0.6f)),                            contentAlignment = Alignment.BottomCenter                        ) {                            val barHeight = (8f + 60f * barFraction).dp                            Box(                                modifier = Modifier.fillMaxWidth().height(barHeight)                                    .clip(RoundedCornerShape(14.dp))                                    .background(                                        if (selected) scheme.primary                                        else scheme.primary.copy(alpha = if (hours > 0f) 0.52f else 0.20f)                                    )                            )                        }
                        Spacer(Modifier.height(6.dp))                        Text(
                            DayNames[(index + firstDayIndex) % 7],                            color = if (selected) scheme.primary else scheme.onSurfaceVariant,                            fontSize = 12.sp,                            fontWeight = if (selected || isToday) FontWeight.Bold else FontWeight.Medium                        )                        Text(                            if (isToday) "TODAY" else dayOf(index).get(Calendar.DAY_OF_MONTH).toString(),                            color = if (isToday) scheme.primary else scheme.onSurfaceVariant,                            fontSize = if (isToday) 8.sp else 9.sp,                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        if (classes.isEmpty()) {
            EmptyCard("No classes yet", "Tap + to add your first class.")
        } else if (selectedClasses.isEmpty()) {
            EmptyCard("Free day", "No classes scheduled on ${dayFmt.format(dayOf(selectedDay).time)}.")
        } else {
            CardBox {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (selectedDay == todayIndex) "TODAY'S SCHEDULE" else "DAILY SCHEDULE",
                            fontWeight = FontWeight.Bold, fontSize = 11.sp,
                            letterSpacing = 1.sp, color = scheme.primary
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            dayFmt.format(dayOf(selectedDay).time),
                            fontWeight = FontWeight.Bold, fontSize = 19.sp, color = scheme.onSurface
                        )
                        Spacer(Modifier.height(9.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(50))
                                    .background(scheme.surfaceVariant.copy(alpha = 0.65f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    "${selectedClasses.size} classes",
                                    color = scheme.onSurfaceVariant, fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(50))
                                    .background(scheme.surfaceVariant.copy(alpha = 0.65f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    durationText(selectedClasses.sumOf { it.endMin - it.startMin }),
                                    color = scheme.onSurfaceVariant, fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    if (selectedDay == todayIndex) {
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(50))
                                .background(scheme.primaryContainer)
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                "TODAY", color = scheme.onPrimaryContainer,
                                fontSize = 9.sp, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.7f), thickness = 1.dp)                Spacer(Modifier.height(14.dp))
                selectedClasses.forEach { cls ->
                    val color = SubjectColors[cls.color.coerceIn(0, 4)]
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.width(58.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                fmtTime(cls.startMin).replace(":00", ""),
                                color = scheme.onSurface, fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                fmtTime(cls.endMin).replace(":00", ""),
                                color = scheme.onSurfaceVariant, fontSize = 10.sp
                            )
                        }
                        Box(
                            modifier = Modifier.weight(1f)
                                .heightIn(min = 72.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(scheme.surface)
                                .border(1.dp, scheme.outlineVariant, RoundedCornerShape(16.dp))
                                .clickable { onEditClass(cls.id) }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.width(5.dp).height(84.dp).background(color))                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        cls.subject,
                                        color = scheme.onSurface, fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold, maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Text(
                                        "Room: ${cls.room.ifBlank { "TBA" }}",                                        color = scheme.onSurfaceVariant, fontSize = 11.sp,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis
                                    )
                                    if (cls.instructor.isNotBlank()) {                                        Text(                                            cls.instructor,                                            color = scheme.onSurfaceVariant, fontSize = 11.sp,                                            maxLines = 1, overflow = TextOverflow.Ellipsis                                        )                                    }                                }
                            }
                        }
                    }
                }
            }            Spacer(Modifier.height(10.dp))            Text(                "Tap a class to edit it. Classes are listed by start time.",                color = scheme.onSurfaceVariant, fontSize = 12.sp,                modifier = Modifier.padding(horizontal = 4.dp)            )        }        Spacer(Modifier.height(28.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Week")
@Composable
private fun WeekScreenPreview() {
    CRTheme(0) {
        WeekScreen(
            repo = previewRepository(),
            userId = 1,
            refreshKey = 0,
            onAddClass = {},
            onEditClass = {},
            onDeleteClass = {}
        )
    }
}
