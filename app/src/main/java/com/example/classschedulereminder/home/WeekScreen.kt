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
    LaunchedEffect(userId, refreshKey) { classes = repo.classes(userId) }

    val from = if (classes.isEmpty()) 7 * 60 else floor((classes.minOf { it.startMin } / 60f)).toInt() * 60
    val to = if (classes.isEmpty()) 21 * 60 else ceil((classes.maxOf { it.endMin } / 60f)).toInt() * 60
    val hourCount = maxOf(1, (to - from) / 60)
    val hourHeight = 72.dp
    val weekFmt = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    val cal = Calendar.getInstance()
    val monday = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    }
    val sunday = Calendar.getInstance().apply {
        timeInMillis = monday.timeInMillis
        add(Calendar.DAY_OF_YEAR, 6)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.height(24.dp))
        Text("${weekFmt.format(monday.time)} – ${weekFmt.format(sunday.time)}", color = scheme.onSurfaceVariant, fontSize = 14.sp)
        Text("Week", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground)
        Spacer(Modifier.height(20.dp))
        Row {
            Spacer(Modifier.width(44.dp))
            Row(modifier = Modifier.weight(1f)) {
                DayNames.forEachIndexed { index, label ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            label, color = if (index == dayIndex(cal.get(Calendar.DAY_OF_WEEK)))
                                scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold, fontSize = 13.sp,
                            modifier = if (index == dayIndex(cal.get(Calendar.DAY_OF_WEEK)))
                                Modifier.clip(RoundedCornerShape(12.dp)).background(scheme.primaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            else Modifier
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row {
            Column(modifier = Modifier.width(44.dp)) {
                repeat(hourCount) { i ->
                    Box(Modifier.height(hourHeight), contentAlignment = Alignment.TopEnd) {
                        Text(
                            fmtTime((from + i * 60) % 1440).replace(":00", ""),
                            color = scheme.onSurfaceVariant, fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp, end = 6.dp)
                        )
                    }
                }
            }
            BoxWithConstraints(
                modifier = Modifier.weight(1f).height(hourHeight * hourCount.toFloat())
                    .clip(RoundedCornerShape(12.dp))
                    .background(scheme.surface)
                    .border(1.dp, scheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                val columnWidth = maxWidth / 7
                repeat(hourCount) { i ->
                    HorizontalDivider(
                        color = scheme.outlineVariant, thickness = 1.dp,
                        modifier = Modifier.offset(y = hourHeight * i.toFloat())
                    )
                }
                if (classes.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "No classes yet", color = scheme.onSurfaceVariant,
                            modifier = Modifier.dashedBorder(1.dp, scheme.outlineVariant, 16.dp)
                                .padding(horizontal = 24.dp, vertical = 20.dp)
                        )
                    }
                } else {
                    classes.forEach { cls ->
                        cls.days.forEach { d ->
                            val di = dayIndex(d)
                            val top = ((cls.startMin - from) / 60f * hourHeight.value).dp
                            val blockHeight = maxOf(34.dp, ((cls.endMin - cls.startMin) / 60f * hourHeight.value).dp)
                            val color = SubjectColors[cls.color.coerceIn(0, 4)]
                            Box(
                                modifier = Modifier
                                    .offset(x = columnWidth * di.toFloat() + 3.dp, y = top)
                                    .width(columnWidth - 6.dp)
                                    .height(blockHeight)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(color.copy(alpha = 0.25f))
                                    .border(1.dp, color, RoundedCornerShape(8.dp))
                                    .clickable { onEditClass(cls.id) }
                                    .padding(horizontal = 3.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    cls.subject,
                                    color = color,
                                    fontSize = 9.sp,
                                    lineHeight = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Tap a block to edit. Times outside class hours are hidden.",
            color = scheme.onSurfaceVariant, fontSize = 12.sp
        )
        Spacer(Modifier.height(24.dp))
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
