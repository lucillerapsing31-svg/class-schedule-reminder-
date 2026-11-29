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
internal fun MainShell(
    repo: Repository,
    userId: Int,
    refreshKey: Int,
    selectedTab: Int,
    onTabChange: (Int) -> Unit,
    onProfile: () -> Unit,
    onShare: () -> Unit,
    onAddClass: () -> Unit,
    onEditClass: (Int) -> Unit,
    onAddTask: () -> Unit,
    onRefresh: () -> Unit,
    onThemeChange: (Int) -> Unit,    onLogout: () -> Unit,    onEditTask: (Int) -> Unit = {}) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var user by remember { mutableStateOf<UserAccount?>(null) }
    LaunchedEffect(userId, refreshKey) { user = repo.userById(userId) }

    val deleteClass: (Int) -> Unit = { id ->
        scope.launch {
            repo.deleteClass(id)
            Alarms.cancelClass(context, id)
            withContext(Dispatchers.Main) { onRefresh() }
            showToast(context, "Class deleted")
        }
    }

    Scaffold(
        containerColor = scheme.background,
        floatingActionButton = {
            if (selectedTab in 0..2) {
                FloatingActionButton(
                    onClick = if (selectedTab == 2) onAddTask else onAddClass,
                    shape = CircleShape,
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(28.dp))
                }
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = scheme.outlineVariant, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().background(scheme.surface)
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    val tabs = listOf(
                        Triple("Today", Icons.Default.Home, 0),
                        Triple("Week", Icons.Default.DateRange, 1),
                        Triple("Tasks", Icons.AutoMirrored.Filled.List, 2),
                        Triple("Smart", Icons.Default.Star, 3),
                        Triple("Settings", Icons.Default.Settings, 4)
                    )
                    tabs.forEach { (label, icon, index) ->
                        val active = selectedTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(if (active) scheme.primaryContainer else Color.Transparent)
                                .clickable { onTabChange(index) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    icon, contentDescription = label,
                                    tint = if (active) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    label, fontSize = 11.sp,
                                    color = if (active) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> TodayScreen(repo, userId, user, refreshKey, onRefresh, onAddClass, onEditClass, onProfile, onTabChange, deleteClass)
                1 -> WeekScreen(repo, userId, refreshKey, onAddClass, onEditClass, deleteClass)
                2 -> TasksScreen(repo, userId, refreshKey, onRefresh, onAddTask, onEditTask)                3 -> SmartScreen(repo, userId, refreshKey, onShare)
                4 -> SettingsScreen(
                    repo, userId, user, onTabChange, onThemeChange, onProfile, onShare, onLogout,                    refreshKey
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Main shell")
@Composable
private fun MainShellPreview() {
    CRTheme(0) {
        MainShell(
            repo = previewRepository(),
            userId = 1,
            refreshKey = 0,
            selectedTab = 0,
            onTabChange = {},
            onProfile = {},
            onShare = {},
            onAddClass = {},
            onEditClass = {},
            onAddTask = {},
            onRefresh = {},
            onThemeChange = {},            onLogout = {}        )
    }
}
