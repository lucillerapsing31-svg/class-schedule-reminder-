package com.example.classschedulereminder.smart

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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.example.classschedulereminder.home.*
import com.example.classschedulereminder.classes.*
import com.example.classschedulereminder.tasks.*
import com.example.classschedulereminder.settings.*
import com.example.classschedulereminder.share.*
import com.example.classschedulereminder.notifications.*

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun SmartScreen(
    repo: Repository,
    userId: Int,
    refreshKey: Int,
    onShare: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var classes by remember { mutableStateOf<List<ClassEntity>>(emptyList()) }
    var tasks by remember { mutableStateOf<List<TaskEntity>>(emptyList()) }
    var friends by remember { mutableStateOf<List<FriendEntity>>(emptyList()) }
    var selectedDay by remember {
        mutableIntStateOf(dayIndex(Calendar.getInstance().get(Calendar.DAY_OF_WEEK)))
    }
    var selectedFriends by remember { mutableStateOf<Set<Int>>(emptySet()) }

    LaunchedEffect(userId, refreshKey) {
        classes = repo.classes(userId)
        tasks = repo.tasks(userId)
        friends = repo.friends(userId)
    }
    LaunchedEffect(friends) { selectedFriends = friends.map { it.id }.toSet() }

    val nowMin = Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }
    val openTasks = tasks.filter { !it.done }.sortedBy { it.dueAt }
    val dueFmt = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.height(24.dp))
        Text("Made for your day", color = scheme.onSurfaceVariant, fontSize = 14.sp)
        Text("Smart insights", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = scheme.onBackground)
        Spacer(Modifier.height(20.dp))

        InsightCard("FREE TOGETHER") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DayNameLong.forEachIndexed { index, label ->
                    Pill(label.take(3), selectedDay == index, { selectedDay = index }, Modifier.weight(1f), dense = true)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Choose a day to see shared free time (7:00 AM-9:00 PM). These are available hours, not class schedules.",
                color = scheme.onSurfaceVariant,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(12.dp))
            if (friends.isEmpty()) {
                Text(
                    "Add friends to find times when you are all free.",
                    color = scheme.onSurface, fontSize = 14.sp
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onShare, modifier = Modifier.height(44.dp)) {
                    Text("Add friends")
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    friends.forEach { friend ->
                        Pill(
                            friend.name,
                            selectedFriends.contains(friend.id),
                            {
                                selectedFriends = if (selectedFriends.contains(friend.id)) {
                                    selectedFriends - friend.id
                                } else selectedFriends + friend.id
                            }
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                val javaDay = javaDayOf(selectedDay)
                val busy = mutableListOf<List<Pair<Int, Int>>>()
                busy.add(classes.filter { it.days.contains(javaDay) }
                    .map { it.startMin to it.endMin })
                friends.filter { selectedFriends.contains(it.id) }.forEach { friend ->
                    busy.add(friend.classes.filter { it.days.contains(javaDay) }
                        .map { it.startMin to it.endMin })
                }
                val windows = freeWindows(busy, selectedDay, nowMin)
                if (windows.isEmpty()) {
                    Text("No shared free window of 30 minutes or more.", color = scheme.onSurfaceVariant, fontSize = 14.sp)
                } else {
                    Text("SHARED FREE TIMES", color = scheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    windows.forEach { (a, b) ->
                        Box(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(scheme.primaryContainer).padding(12.dp)
                        ) {
                            Text(
                                "${fmtTime(a)} to ${fmtTime(b)}",
                                color = scheme.onPrimaryContainer, fontWeight = FontWeight.Bold, fontSize = 14.sp
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Friends' schedules are snapshots. Scan their QR again to update.",
                color = scheme.onSurfaceVariant, fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(16.dp))
        InsightCard("UPCOMING DEADLINES") {
            if (openTasks.isEmpty()) {
                Text(
                    "No pending tasks. Add an assignment, quiz, project, activity, or exam in Tasks.",
                    color = scheme.onSurface, fontSize = 14.sp
                )
            } else {
                openTasks.take(5).forEachIndexed { index, task ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(8.dp).clip(CircleShape).background(scheme.primary)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                task.title,
                                color = scheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                listOf(
                                    task.kind.ifBlank { "Task" },
                                    task.subject.ifBlank { "No subject" }
                                ).joinToString(" · "),
                                color = scheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            val d = daysUntil(task.dueAt)
                            Text(
                                when {                                    d < 0 -> "Overdue"                                    d == 0 -> "Today"                                    d == 1 -> "1 day"                                    else -> "$d days"                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = when {
                                    d <= 1 -> scheme.error
                                    d <= 3 -> scheme.primary
                                    else -> scheme.onSurface
                                }
                            )
                            Text(
                                dueFmt.format(Date(task.dueAt)),
                                color = scheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }
                    if (index < minOf(openTasks.size, 5) - 1) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(
                            color = scheme.outlineVariant,
                            thickness = 1.dp
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
                if (openTasks.size > 5) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "+${openTasks.size - 5} more in Tasks",
                        color = scheme.onSurfaceVariant, fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Smart")
@Composable
private fun SmartScreenPreview() {
    CRTheme(0) {
        SmartScreen(
            repo = previewRepository(),
            userId = 1,
            refreshKey = 0,
            onShare = {}
        )
    }
}
