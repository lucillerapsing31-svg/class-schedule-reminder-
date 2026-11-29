package com.example.classschedulereminder.share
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.graphics.FilterQuality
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
import com.example.classschedulereminder.notifications.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ShareScreen(
    repo: Repository,
    userId: Int,
    refreshKey: Int,
    onClose: () -> Unit,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme
    var classes by remember { mutableStateOf<List<ClassEntity>>(emptyList()) }
    var friends by remember { mutableStateOf<List<FriendEntity>>(emptyList()) }
    var name by remember { mutableStateOf("") }
    var pasted by rememberSaveable { mutableStateOf("") }
    var scanning by remember { mutableStateOf(false) }

    LaunchedEffect(userId, refreshKey) {
        classes = repo.classes(userId)
        friends = repo.friends(userId)
        name = repo.userById(userId)?.name.orEmpty()
    }

    val code = remember(name, classes) { QrCode.text(name.ifBlank { "Classmate" }, classes) }
    val qrBitmap = remember(code) { if (classes.isEmpty()) null else QrCode.bitmap(code) }

    fun importCode(raw: String) {
        val snapshot = QrCode.parse(raw.trim())
        if (snapshot == null) {
            showToast(context, "That code is not a Class Reminder schedule")
            return
        }
        scope.launch {
            repo.importFriend(userId, snapshot)
            withContext(Dispatchers.Main) {
                pasted = ""
                onRefresh()
                showToast(context, "${snapshot.name} added to your friends")
            }
        }
    }

    if (scanning) {
        QrScannerScreen(
            onQrCode = { value ->
                scanning = false
                importCode(value)
            },
            onInvalidCode = {
                showToast(context, "That QR code is not a Class Reminder schedule")
            },
            onClose = { scanning = false }
        )
        return
    }

    Scaffold(
        containerColor = scheme.background,
        topBar = { OverlayTopBar("Share with friends", onClose) }    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            CardBox {
                Text("My schedule QR", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = scheme.onSurface)
                Spacer(Modifier.height(14.dp))
                if (classes.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(260.dp)
                            .dashedBorder(1.dp, scheme.outlineVariant)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Your QR code appears here after you add a class",
                            color = scheme.onSurfaceVariant, textAlign = TextAlign.Center
                        )
                    }
                } else if (qrBitmap == null) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(260.dp)
                            .dashedBorder(1.dp, scheme.outlineVariant).padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Code too large for a QR image. Use Copy code.",
                            color = scheme.onSurfaceVariant, textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "My schedule QR code",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.None
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Open Class Reminder on another phone, tap \"Scan friend's QR\", and point the camera here. You can also share the code text below.",
                    color = scheme.onSurfaceVariant, fontSize = 12.sp
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Class Reminder code", code))
                            showToast(context, "Code copied")
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Copy code", color = scheme.onSurface) }
                    OutlinedButton(
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, code)
                            }
                            context.startActivity(Intent.createChooser(send, "Share schedule code"))
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Share code", color = scheme.onSurface) }
                }
            }
            Spacer(Modifier.height(16.dp))
            CardBox {
                Text("Add a friend", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = scheme.onSurface)
                Spacer(Modifier.height(14.dp))
                Button(onClick = { scanning = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text("Scan friend's QR")
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = pasted, onValueChange = { pasted = it },
                    label = { Text("Or paste a friend's code") },
                    modifier = Modifier.fillMaxWidth().height(64.dp), singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { importCode(pasted) },
                    enabled = pasted.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Import code") }
            }
            Spacer(Modifier.height(16.dp))
            CardBox {
                Text("Friends", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = scheme.onSurface)
                Spacer(Modifier.height(12.dp))
                if (friends.isEmpty()) {
                    Text("No friends added yet", color = scheme.onSurfaceVariant, fontSize = 14.sp)
                } else {
                    friends.forEach { friend ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(friend.name, 44.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(friend.name, fontWeight = FontWeight.Bold, color = scheme.onSurface)
                                Text(
                                    "${friend.classes.size} classes",
                                    color = scheme.onSurfaceVariant, fontSize = 13.sp
                                )
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        repo.deleteFriend(friend.id)
                                        withContext(Dispatchers.Main) { onRefresh() }
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove friend", tint = scheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Share")
@Composable
private fun ShareScreenPreview() {
    CRTheme(0) {
        ShareScreen(
            repo = previewRepository(),
            userId = 1,
            refreshKey = 0,
            onClose = {},
            onRefresh = {}
        )
    }
}
