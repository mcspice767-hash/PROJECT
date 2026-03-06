package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.CheckInTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

data class SchoolClass(
    val name: String,
    val subject: String,
    val studentCount: Int
)

data class Student(
    val name: String,
    val id: String
)

data class AttendanceRecord(
    val studentId: String,
    val studentName: String,
    val className: String,
    val presentDays: Int,
    val totalDays: Int
)

data class GpsRecord(
    val studentName: String,
    val time: String,
    val status: String,
    val location: String
)

val sampleClasses = listOf(
    SchoolClass("Class A", "Mathematics", 5),
    SchoolClass("Class B", "Science", 5),
    SchoolClass("Class C", "English", 5),
    SchoolClass("Class D", "History", 5),
    SchoolClass("Class E", "Computer Science", 5)
)

val classStudents = mapOf(
    "Class A" to listOf(
        Student("John Smith", "A001"),
        Student("Mary Johnson", "A002"),
        Student("Peter Brown", "A003"),
        Student("Alice Davis", "A004"),
        Student("James Wilson", "A005")
    ),
    "Class B" to listOf(
        Student("Emma Taylor", "B001"),
        Student("Liam Anderson", "B002"),
        Student("Olivia Thomas", "B003"),
        Student("Noah Jackson", "B004"),
        Student("Sophia White", "B005")
    ),
    "Class C" to listOf(
        Student("Isabella Harris", "C001"),
        Student("Mason Martin", "C002"),
        Student("Ava Thompson", "C003"),
        Student("Ethan Garcia", "C004"),
        Student("Mia Martinez", "C005")
    ),
    "Class D" to listOf(
        Student("Lucas Robinson", "D001"),
        Student("Charlotte Clark", "D002"),
        Student("Amelia Lewis", "D003"),
        Student("Benjamin Lee", "D004"),
        Student("Harper Walker", "D005")
    ),
    "Class E" to listOf(
        Student("Evelyn Hall", "E001"),
        Student("Alexander Allen", "E002"),
        Student("Abigail Young", "E003"),
        Student("Henry Hernandez", "E004"),
        Student("Emily King", "E005")
    )
)

val sampleReports = listOf(
    AttendanceRecord("A001", "John Smith", "Class A", 8, 10),
    AttendanceRecord("A002", "Mary Johnson", "Class A", 9, 10),
    AttendanceRecord("A003", "Peter Brown", "Class A", 7, 10),
    AttendanceRecord("A004", "Alice Davis", "Class A", 10, 10),
    AttendanceRecord("A005", "James Wilson", "Class A", 6, 10),
    AttendanceRecord("B001", "Emma Taylor", "Class B", 9, 10),
    AttendanceRecord("B002", "Liam Anderson", "Class B", 8, 10),
    AttendanceRecord("B003", "Olivia Thomas", "Class B", 10, 10),
    AttendanceRecord("B004", "Noah Jackson", "Class B", 5, 10),
    AttendanceRecord("B005", "Sophia White", "Class B", 7, 10)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CheckInTheme {
                AppNavigator()
            }
        }
    }
}

@Composable
fun AppNavigator() {
    var currentScreen by remember { mutableStateOf("splash") }
    var loggedInUser by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf<SchoolClass?>(null) }
    val gpsRecords = remember { mutableStateListOf<GpsRecord>() }

    when (currentScreen) {
        "splash" -> SplashScreen(onFinished = { currentScreen = "login" })
        "login" -> LoginScreen(onLogin = { username ->
            loggedInUser = username
            currentScreen = "home"
        })
        "home" -> HomeScreen(username = loggedInUser, onNavigate = { currentScreen = it })
        "classes" -> ClassListScreen(
            onBack = { currentScreen = "home" },
            onClassClick = { schoolClass ->
                selectedClass = schoolClass
                currentScreen = "attendance"
            }
        )
        "attendance" -> selectedClass?.let { schoolClass ->
            AttendanceScreen(
                schoolClass = schoolClass,
                onBack = { currentScreen = "classes" },
                onSaved = { currentScreen = "classes" }
            )
        }
        "reports" -> ReportsScreen(onBack = { currentScreen = "home" })
        "gps" -> GpsAttendanceScreen(
            username = loggedInUser,
            gpsRecords = gpsRecords,
            onBack = { currentScreen = "home" }
        )
        "profile" -> ProfileScreen(
            username = loggedInUser,
            onBack = { currentScreen = "home" },
            onLogout = { currentScreen = "login" }
        )
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var alpha by remember { mutableStateOf(0f) }
    val animatedAlpha by animateFloatAsState(
        targetValue = alpha,
        animationSpec = tween(durationMillis = 1500)
    )
    LaunchedEffect(Unit) {
        alpha = 1f
        delay(2500)
        onFinished()
    }
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF2196F3)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(animatedAlpha)
        ) {
            Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null,
                tint = Color.White, modifier = Modifier.size(90.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("CheckIn", fontSize = 38.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Student Attendance Management", fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
fun LoginScreen(onLogin: (String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize().background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null,
                tint = Color(0xFF2196F3), modifier = Modifier.size(72.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("CheckIn", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2196F3))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Login to your teacher account", fontSize = 14.sp, color = Color(0xFF757575))
            Spacer(modifier = Modifier.height(36.dp))
            OutlinedTextField(
                value = username, onValueChange = { username = it },
                label = { Text("Username") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = Color(0xFF2196F3)) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFF2196F3)) },
                trailingIcon = {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = null, tint = Color(0xFF757575),
                        modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                    )
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
            )
            if (errorMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorMessage, color = Color(0xFFE53935), fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = {
                    when {
                        username.isBlank() -> errorMessage = "Please enter your username"
                        password.isBlank() -> errorMessage = "Please enter your password"
                        password.length < 4 -> errorMessage = "Password too short"
                        else -> onLogin(username)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
            ) {
                Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun HomeScreen(username: String, onNavigate: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.White).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null,
            tint = Color(0xFF2196F3), modifier = Modifier.size(56.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Text("Welcome, $username 👋", fontSize = 26.sp,
            fontWeight = FontWeight.Bold, color = Color(0xFF2196F3))
        Spacer(modifier = Modifier.height(4.dp))
        Text("What would you like to do today?", fontSize = 14.sp, color = Color(0xFF757575))
        Spacer(modifier = Modifier.height(48.dp))
        DashboardButton("View Classes", Icons.Filled.Class) { onNavigate("classes") }
        Spacer(modifier = Modifier.height(16.dp))
        DashboardButton("GPS Attendance", Icons.Filled.LocationOn) { onNavigate("gps") }
        Spacer(modifier = Modifier.height(16.dp))
        DashboardButton("Reports", Icons.Filled.BarChart) { onNavigate("reports") }
        Spacer(modifier = Modifier.height(16.dp))
        DashboardButton("Profile", Icons.Filled.Person) { onNavigate("profile") }
    }
}

@Composable
fun GpsAttendanceScreen(
    username: String,
    gpsRecords: MutableList<GpsRecord>,
    onBack: () -> Unit
) {
    var isScanning by remember { mutableStateOf(false) }
    var scanResult by remember { mutableStateOf("") }
    var resultColor by remember { mutableStateOf(Color.Gray) }
    var scanProgress by remember { mutableStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = scanProgress,
        animationSpec = tween(durationMillis = 2000)
    )

    val schoolLat = 3.8480
    val schoolLng = 11.5021
    val schoolRadius = 100

    LaunchedEffect(isScanning) {
        if (isScanning) {
            scanProgress = 1f
            delay(2000)
            val isInside = (0..1).random() == 1
            val currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val minute = Calendar.getInstance().get(Calendar.MINUTE)
            val isLate = hour > 7 || (hour == 7 && minute > 30)

            if (isInside) {
                val status = if (isLate) "Late" else "Present"
                scanResult = "✅ Inside School Zone!\nAttendance marked: $status\nTime: $currentTime"
                resultColor = if (isLate) Color(0xFFFF9800) else Color(0xFF4CAF50)
                gpsRecords.add(
                    GpsRecord(
                        studentName = username,
                        time = currentTime,
                        status = status,
                        location = "Lat: $schoolLat, Lng: $schoolLng"
                    )
                )
            } else {
                scanResult = "❌ Outside School Zone!\nYou are not within 100m of the school.\nAttendance not marked."
                resultColor = Color(0xFFE53935)
            }
            isScanning = false
            scanProgress = 0f
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back",
                tint = Color(0xFF2196F3), modifier = Modifier.size(28.dp).clickable { onBack() })
            Spacer(modifier = Modifier.width(12.dp))
            Text("GPS Attendance", fontSize = 26.sp,
                fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2196F3)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.School, contentDescription = null,
                        tint = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("School Location", fontSize = 16.sp,
                        fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Latitude: $schoolLat", fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
                Text("Longitude: $schoolLng", fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
                Text("Radius: ${schoolRadius}m", fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(100.dp).background(
                        color = if (isScanning) Color(0xFFE3F2FD) else Color(0xFFF5F5F5),
                        shape = CircleShape
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = if (isScanning) Color(0xFF2196F3) else Color(0xFF9E9E9E),
                        modifier = Modifier.size(52.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (isScanning) {
                    Text("Scanning GPS location...", fontSize = 14.sp,
                        color = Color(0xFF2196F3), fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = Color(0xFF2196F3),
                        trackColor = Color(0xFFE3F2FD)
                    )
                } else if (scanResult.isNotBlank()) {
                    Text(scanResult, fontSize = 14.sp, color = resultColor,
                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                } else {
                    Text("Tap the button below to\ncheck your location",
                        fontSize = 14.sp, color = Color(0xFF757575),
                        textAlign = TextAlign.Center)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                if (!isScanning) {
                    scanResult = ""
                    isScanning = true
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isScanning) Color(0xFF9E9E9E) else Color(0xFF2196F3)
            ),
            enabled = !isScanning
        ) {
            Icon(Icons.Filled.MyLocation, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                if (isScanning) "Scanning..." else "Check My Location",
                fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White
            )
        }
        if (gpsRecords.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Recent Check-ins", fontSize = 16.sp,
                fontWeight = FontWeight.Bold, color = Color(0xFF212121))
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(gpsRecords.reversed()) { record ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null,
                                tint = Color(0xFF2196F3), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(record.studentName, fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                                Text(record.location, fontSize = 11.sp, color = Color(0xFF757575))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Box(
                                    modifier = Modifier.background(
                                        color = if (record.status == "Present") Color(0xFF4CAF50)
                                        else Color(0xFFFF9800),
                                        shape = RoundedCornerShape(6.dp)
                                    ).padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(record.status, fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(record.time, fontSize = 11.sp, color = Color(0xFF757575))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClassListScreen(onBack: () -> Unit, onClassClick: (SchoolClass) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back",
                tint = Color(0xFF2196F3), modifier = Modifier.size(28.dp).clickable { onBack() })
            Spacer(modifier = Modifier.width(12.dp))
            Text("Classes", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("${sampleClasses.size} classes available", fontSize = 13.sp,
            color = Color(0xFF2196F3), fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(sampleClasses) { schoolClass ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onClassClick(schoolClass) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2196F3)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Filled.Class, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(schoolClass.name, fontSize = 18.sp,
                                fontWeight = FontWeight.Bold, color = Color.White)
                            Text(schoolClass.subject, fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.85f))
                            Text("${schoolClass.studentCount} students", fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceScreen(
    schoolClass: SchoolClass,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val students = classStudents[schoolClass.name] ?: emptyList()
    val attendanceMap = remember {
        mutableStateMapOf<String, Boolean>().apply {
            students.forEach { put(it.id, true) }
        }
    }
    var showSavedDialog by remember { mutableStateOf(false) }

    if (showSavedDialog) {
        AlertDialog(
            onDismissRequest = { showSavedDialog = false },
            title = { Text("Attendance Saved!") },
            text = { Text("Attendance for ${schoolClass.name} has been saved successfully.") },
            confirmButton = {
                TextButton(onClick = { showSavedDialog = false; onSaved() }) {
                    Text("OK", color = Color(0xFF2196F3))
                }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back",
                tint = Color(0xFF2196F3), modifier = Modifier.size(28.dp).clickable { onBack() })
            Spacer(modifier = Modifier.width(12.dp))
            Text("Mark Attendance", fontSize = 26.sp,
                fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text("${schoolClass.name} — ${schoolClass.subject}", fontSize = 13.sp,
            color = Color(0xFF2196F3), fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.People, contentDescription = null,
                    tint = Color(0xFF2196F3), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Present: ${attendanceMap.values.count { it }}  |  Absent: ${attendanceMap.values.count { !it }}",
                    fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2196F3)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(students) { student ->
                val isPresent = attendanceMap[student.id] ?: true
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.name, fontSize = 15.sp,
                                fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                            Text("ID: ${student.id}", fontSize = 12.sp, color = Color(0xFF757575))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = if (isPresent) Color(0xFF4CAF50) else Color(0xFFE53935),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    if (isPresent) "Present" else "Absent",
                                    fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = isPresent,
                                onCheckedChange = { attendanceMap[student.id] = it },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = Color(0xFF4CAF50),
                                    uncheckedTrackColor = Color(0xFFE53935)
                                )
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { showSavedDialog = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
        ) {
            Icon(Icons.Filled.Save, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Attendance", fontSize = 16.sp,
                fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun ReportsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back",
                tint = Color(0xFF2196F3), modifier = Modifier.size(28.dp).clickable { onBack() })
            Spacer(modifier = Modifier.width(12.dp))
            Text("Attendance Reports", fontSize = 26.sp,
                fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("${sampleReports.size} student records", fontSize = 13.sp,
            color = Color(0xFF2196F3), fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${sampleReports.size}", fontSize = 22.sp,
                        fontWeight = FontWeight.Bold, color = Color(0xFF2196F3))
                    Text("Total Students", fontSize = 12.sp, color = Color(0xFF757575))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${sampleReports.count { it.presentDays >= 8 }}", fontSize = 22.sp,
                        fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                    Text("Good Attendance", fontSize = 12.sp, color = Color(0xFF757575))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${sampleReports.count { it.presentDays < 8 }}", fontSize = 22.sp,
                        fontWeight = FontWeight.Bold, color = Color(0xFFE53935))
                    Text("Low Attendance", fontSize = 12.sp, color = Color(0xFF757575))
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(sampleReports) { record ->
                val percentage = (record.presentDays * 100) / record.totalDays
                val statusColor = if (percentage >= 80) Color(0xFF4CAF50) else Color(0xFFE53935)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).background(
                                color = statusColor.copy(alpha = 0.15f), shape = CircleShape
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$percentage%", fontSize = 11.sp,
                                fontWeight = FontWeight.Bold, color = statusColor)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(record.studentName, fontSize = 15.sp,
                                fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                            Text(record.className, fontSize = 12.sp, color = Color(0xFF757575))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${record.presentDays}/${record.totalDays}", fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, color = statusColor)
                            Text("days present", fontSize = 11.sp, color = Color(0xFF757575))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(username: String, onBack: () -> Unit, onLogout: () -> Unit) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("Logout", color = Color(0xFFE53935))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back",
                tint = Color(0xFF2196F3), modifier = Modifier.size(28.dp).clickable { onBack() })
            Spacer(modifier = Modifier.width(12.dp))
            Text("Profile", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
        Spacer(modifier = Modifier.height(32.dp))
        Box(
            modifier = Modifier.size(80.dp).background(Color(0xFF2196F3), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(username.first().uppercaseChar().toString(), fontSize = 32.sp,
                fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(username, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        Spacer(modifier = Modifier.height(4.dp))
        Text("Teacher", fontSize = 14.sp, color = Color(0xFF757575))
        Spacer(modifier = Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Teacher Info", fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, color = Color(0xFF2196F3))
                Spacer(modifier = Modifier.height(8.dp))
                ProfileRow("Username", username)
                ProfileRow("Role", "Teacher")
                ProfileRow("Classes", "${sampleClasses.size}")
                ProfileRow("Total Students", "${sampleClasses.sumOf { it.studentCount }}")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
        ) {
            Icon(Icons.Filled.Logout, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun ProfileRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text("$label: ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF757575))
        Text(value, fontSize = 14.sp, color = Color(0xFF212121))
    }
}

@Composable
fun DashboardButton(title: String, icon: ImageVector, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.White,
            modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}