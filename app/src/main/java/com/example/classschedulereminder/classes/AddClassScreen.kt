package com.example.classschedulereminder.classes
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
import com.example.classschedulereminder.tasks.*
import com.example.classschedulereminder.smart.*
import com.example.classschedulereminder.settings.*
import com.example.classschedulereminder.share.*
import com.example.classschedulereminder.notifications.*

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
internal fun AddClassScreen(
    repo: Repository,
    userId: Int,
    classId: Int,
    onClose: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme
    var subject by rememberSaveable(classId) { mutableStateOf("") }
    var instructor by rememberSaveable(classId) { mutableStateOf("") }
    var room by rememberSaveable(classId) { mutableStateOf("") }
    var color by rememberSaveable(classId) { mutableIntStateOf(0) }
    var daysText by rememberSaveable(classId) { mutableStateOf("") }
    val days: Set<Int> = daysText.map { it.toString().toInt() }.toSet()
    var startMin by rememberSaveable(classId) { mutableIntStateOf(-1) }
    var endMin by rememberSaveable(classId) { mutableIntStateOf(-1) }
    var remind by rememberSaveable(classId) { mutableIntStateOf(15) }
    var allClasses by remember { mutableStateOf<List<ClassEntity>>(emptyList()) }
    var loaded by remember(classId) { mutableStateOf(classId == 0) }

    LaunchedEffect(classId, userId) {
        val defaultRemind = repo.settings(userId).defaultRemind
        allClasses = repo.classes(userId)
        if (classId > 0) {
            val cls = repo.classById(classId)
            if (cls != null) {
                subject = cls.subject
                instructor = cls.instructor
                room = cls.room
                color = cls.color
                daysText = cls.days.distinct().sorted().joinToString("")
                startMin = cls.startMin
                endMin = cls.endMin
                remind = cls.remindMin
            }
        } else {
            remind = defaultRemind
        }
        loaded = true
    }

    val overlap = if (startMin >= 0 && endMin > startMin) {
        allClasses.firstOrNull { other ->
            other.id != classId &&
                other.days.any { days.contains(it) } &&
                other.startMin < endMin && startMin < other.endMin
        }
    } else null

    Scaffold(
        containerColor = scheme.background,
        topBar = {
            OverlayTopBar(
                if (classId > 0) "Edit class" else "Add class",
                onClose,
                if (classId > 0) {
                    {
                        scope.launch {
                            repo.deleteClass(classId)
                            Alarms.cancelClass(context, classId)
                            withContext(Dispatchers.Main) { onSaved() }
                        }
                    }
                } else null
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            if (!loaded) {
                Box(Modifier.fillMaxWidth().height(140.dp).dashedBorder(1.dp, scheme.outlineVariant))
                Spacer(Modifier.height(16.dp))
            }
            OutlinedTextField(
                value = subject, onValueChange = { subject = it }, label = { Text("Subject") },
                modifier = Modifier.fillMaxWidth().height(64.dp), singleLine = true
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = instructor, onValueChange = { instructor = it }, label = { Text("Instructor") },
                modifier = Modifier.fillMaxWidth().height(64.dp), singleLine = true
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = room, onValueChange = { room = it }, label = { Text("Room") },
                modifier = Modifier.fillMaxWidth().height(64.dp), singleLine = true
            )
            Spacer(Modifier.height(20.dp))
            Text("Color", color = scheme.onSurfaceVariant, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SubjectColors.forEachIndexed { index, swatch ->
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                            .background(swatch)
                            .border(
                                if (color == index) 3.dp else 1.dp,
                                if (color == index) scheme.onSurface else scheme.outlineVariant,
                                CircleShape
                            )
                            .clickable { color = index }
                    ) {
                        if (color == index) {
                            Icon(
                                Icons.Default.Check, contentDescription = "Selected color",
                                tint = Color.White, modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Days", color = scheme.onSurfaceVariant, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DayOptions.forEach { (day, label) ->
                    val selected = days.contains(day)
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                            .background(if (selected) scheme.primaryContainer else Color.Transparent)
                            .border(1.dp, if (selected) scheme.primary else scheme.outlineVariant, CircleShape)
                            .clickable {
                                val dayChar = day.toString()[0]
                                daysText = if (selected) {
                                    daysText.filter { it != dayChar }
                                } else {
                                    (daysText + dayChar).toCharArray().sorted().joinToString("")
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = if (selected) scheme.onPrimaryContainer else scheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        val initial = Calendar.getInstance().apply {
                            if (startMin >= 0) {
                                set(Calendar.HOUR_OF_DAY, startMin / 60)
                                set(Calendar.MINUTE, startMin % 60)
                            }
                        }
                        TimePickerDialog(
                            context,
                            { _, h, m -> startMin = h * 60 + m },
                            initial.get(Calendar.HOUR_OF_DAY), initial.get(Calendar.MINUTE), false
                        ).show()
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(if (startMin < 0) "Starts: set time" else "Starts: ${fmtTime(startMin)}", color = scheme.onSurface)
                }
                OutlinedButton(
                    onClick = {
                        val initial = Calendar.getInstance().apply {
                            if (endMin >= 0) {
                                set(Calendar.HOUR_OF_DAY, endMin / 60)
                                set(Calendar.MINUTE, endMin % 60)
                            }
                        }
                        TimePickerDialog(
                            context,
                            { _, h, m -> endMin = h * 60 + m },
                            initial.get(Calendar.HOUR_OF_DAY), initial.get(Calendar.MINUTE), false
                        ).show()
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(if (endMin < 0) "Ends: set time" else "Ends: ${fmtTime(endMin)}", color = scheme.onSurface)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Remind me", color = scheme.onSurfaceVariant, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RemindOptions.forEach { value ->
                    Pill("$value min", remind == value, { remind = value }, Modifier.weight(1f), dense = true)
                }
            }
            if (overlap != null) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Overlaps with ${overlap.subject} (${fmtTime(overlap.startMin)} - ${fmtTime(overlap.endMin)}).",
                    color = scheme.error, fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(24.dp))
            val valid = subject.isNotBlank() && days.isNotEmpty() && startMin >= 0 && endMin > startMin
            Button(
                onClick = {
                    scope.launch {
                        val draft = ClassDraft(
                            subject, instructor, room, color, startMin, endMin, remind, days.toList()
                        )
                        val savedId = repo.saveClass(userId, draft, if (classId > 0) classId else null)
                        val saved = repo.classById(savedId.toInt())
                        if (saved != null) Alarms.scheduleClass(context, userId, saved)
                        withContext(Dispatchers.Main) { onSaved() }
                    }
                },
                enabled = valid,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text("Save class") }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Add class")
@Composable
private fun AddClassScreenPreview() {
    CRTheme(0) {
        AddClassScreen(
            repo = previewRepository(),
            userId = 1,
            classId = 0,
            onClose = {},
            onSaved = {}
        )
    }
}
