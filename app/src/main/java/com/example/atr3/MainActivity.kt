package com.example.atr3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.atr3.ui.theme.ATR3Theme
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import android.net.Uri
import android.content.Intent
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import android.content.Context
import androidx.core.content.FileProvider
import android.Manifest
import android.os.Environment
import androidx.core.app.ActivityCompat
import android.content.pm.PackageManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.os.Build
import android.view.WindowInsets
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Logout
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.Brush
import android.content.SharedPreferences
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import org.json.JSONArray
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Make app draw behind system bars
        WindowCompat.setDecorFitsSystemWindows(window, false)
        // Set status bar color to transparent
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        // Optionally, set navigation bar color to transparent
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        // Optionally, set light status bar icons if background is light
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        enableEdgeToEdge()
        setContent {
            ATR3Theme {
                val navController = rememberNavController()
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("splash") {
                            SplashScreen(navController = navController)
                        }
                        composable("home") {
                            HomeScreen(navController = navController)
                        }
                        composable("form/{section}") { backStackEntry ->
                            val section = backStackEntry.arguments?.getString("section") ?: ""
                            InfoFormScreen(section = section, navController = navController)
                        }
                        composable("success") {
                            SuccessScreen(navController = navController)
                        }
                        composable("previousComplaints") {
                            PreviousComplaintsScreen()
                        }
                        composable("adminLogin") {
                            AdminLoginScreen(navController = navController)
                        }
                        composable("adminDashboard") {
                            AdminDashboardScreen(navController = navController)
                        }
                        composable("viewAllComplaints") {
                            ViewAllComplaintsScreen(navController = navController)
                        }
                        composable("markComplaintSolved/{complaintId}") { backStackEntry ->
                            val complaintId = backStackEntry.arguments?.getString("complaintId") ?: ""
                            MarkComplaintSolvedScreen(complaintId = complaintId, navController = navController)
                        }
                        composable("checkStatus") {
                            CheckStatusScreen(navController = navController)
                        }
                        composable("principalDashboard") {
                            PrincipalDashboardScreen(navController = navController)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier, navController: NavHostController) {
    val gridItems = listOf(
        Pair("Security", Icons.Filled.Security),
        Pair("Housekeeping", Icons.Filled.Home),
        Pair("Store", Icons.Filled.Store),
        Pair("Maintenance", Icons.Filled.Build)
    )
    // Animation for logo
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(true) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900)
        )
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900)
        )
    }
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        // Background image
        Image(
            painter = painterResource(id = R.drawable.home1),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // Foreground content
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            Image(
                painter = painterResource(id = R.drawable.atria),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(120.dp)
                    .graphicsLayer(
                        scaleX = scale.value,
                        scaleY = scale.value,
                        alpha = alpha.value
                    )
            )
            Spacer(modifier = Modifier.height(96.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .height(400.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(gridItems) { (item, icon) ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                        elevation = CardDefaults.cardElevation(8.dp),
                        modifier = Modifier
                            .height(140.dp)
                            .clickable { navController.navigate("form/${item}") }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = "$item Icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp,
                                        color = Color.Black
                                    )
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Row(
                modifier = Modifier.padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = { navController.navigate("previousComplaints") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Previous Complaints")
                }
                Spacer(modifier = Modifier.width(16.dp))
                Button(
                    onClick = { navController.navigate("adminLogin") },
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color.Red.copy(alpha = 0.8f)
                    )
                ) {
                    Text("Admin Login", color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { navController.navigate("principalDashboard") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1976D2).copy(alpha = 0.8f)
                )
            ) {
                Text("🧑‍💼 Principal Dashboard", color = Color.White)
            }
        }
    }
}

@Composable
fun InfoFormScreen(section: String, navController: NavHostController? = null) {
    val context = LocalContext.current
    val name = remember { mutableStateOf("") }
    val location = remember { mutableStateOf("") }
    val details = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val imageUri = remember { mutableStateOf<Uri?>(null) }
    val cameraImageUri = remember { mutableStateOf<Uri?>(null) }
    val activity = LocalContext.current as ComponentActivity
    val cameraPermissionGranted = remember { mutableStateOf(false) }

    // Animation for logo
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(true) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900)
        )
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900)
        )
    }

    // Check camera permission
    LaunchedEffect(Unit) {
        cameraPermissionGranted.value = ActivityCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Launcher for requesting camera permission
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraPermissionGranted.value = granted
    }

    // Launcher for gallery
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri.value = uri
    }

    // Launcher for camera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            imageUri.value = cameraImageUri.value
        }
    }

    fun launchCamera() {
        if (!cameraPermissionGranted.value) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
            return
        }
        val photoFile = File.createTempFile(
            "camera_capture_", ".jpg", context.cacheDir
        )
        val uri = FileProvider.getUriForFile(
            context,
            "com.example.atr3.provider",
            photoFile
        )
        cameraImageUri.value = uri
        cameraLauncher.launch(uri)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFB3E5FC), // Light blue
                        Color.White
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(Color.White, shape = RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Image(
                painter = painterResource(id = R.drawable.atria),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(100.dp)
                    .graphicsLayer(
                        scaleX = scale.value,
                        scaleY = scale.value,
                        alpha = alpha.value
                    )
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "$section Complaint",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                ),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(
                value = name.value,
                onValueChange = { name.value = it },
                label = { Text("Name", color = Color.Black) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black)
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = location.value,
                onValueChange = { location.value = it },
                label = { Text("Location", color = Color.Black) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black)
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = details.value,
                onValueChange = { details.value = it },
                label = { Text("Details", color = Color.Black) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black)
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = email.value,
                onValueChange = { email.value = it },
                label = { Text("Email (Required)", color = Color.Black) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Attach Image",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, color = Color.Black),
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                androidx.compose.material3.IconButton(onClick = { galleryLauncher.launch("image/*") }) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = "Pick from Gallery",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                androidx.compose.material3.IconButton(onClick = { launchCamera() }) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = "Capture from Camera",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            imageUri.value?.let { uri ->
                val inputStream = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                bitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.size(120.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                val nameValue = name.value
                val locationValue = location.value
                val detailsValue = details.value
                val emailValue = email.value
                val imageValue = imageUri.value
                
                // Validate email
                if (emailValue.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(emailValue).matches()) {
                    Toast.makeText(context, "Please enter a valid email address.", Toast.LENGTH_LONG).show()
                    return@Button
                }
                
                saveComplaintLocally(context, section, nameValue, locationValue, detailsValue, emailValue)
                // Check if image file is valid (if using camera or gallery)
                if (imageValue != null) {
                    val inputStream = try { context.contentResolver.openInputStream(imageValue) } catch (e: Exception) { null }
                    val valid = inputStream?.available() ?: 0 > 0
                    inputStream?.close()
                    if (!valid) {
                        Toast.makeText(context, "Image file is invalid or empty.", Toast.LENGTH_LONG).show()
                        return@Button
                    }
                }
                sendFormDataWithImage(
                    nameValue, locationValue, detailsValue, emailValue, imageValue, context
                )
                navController?.navigate("success")
            }) {
                Text("Submit", color = Color.Black)
            }
        }
    }
}

fun sendFormDataWithImage(
    name: String,
    location: String,
    details: String,
    email: String,
    imageUri: Uri?,
    context: Context
) {
    val client = OkHttpClient()
    val contentResolver = context.contentResolver
    val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
        .addFormDataPart("name", name)
        .addFormDataPart("location", location)
        .addFormDataPart("details", details)
        .addFormDataPart("email", email)

    imageUri?.let { uri ->
        val inputStream = contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("upload", ".jpg", context.cacheDir)
        inputStream?.use { input ->
            tempFile.outputStream().use { output -> input.copyTo(output) }
        }
        builder.addFormDataPart(
            "image", "image.jpg",
            tempFile.asRequestBody("image/*".toMediaTypeOrNull())
        )
    }

    val requestBody = builder.build()
    val request = Request.Builder()
        .url("https://e3bf35033b49.ngrok-free.app/sendForm")
        .post(requestBody)
        .build()

    client.newCall(request).enqueue(object : okhttp3.Callback {
        override fun onFailure(call: okhttp3.Call, e: IOException) {
            // Optionally log or handle error
        }
        override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
            // Optionally log or handle response
        }
    })
}

@Composable
fun SuccessScreen(navController: NavHostController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE8F5E9)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Success",
                tint = Color(0xFF43A047),
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Successfully registered complaint!",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Please await for quick resolve.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color(0xFF388E3C),
                    fontStyle = FontStyle.Italic,
                    fontSize = 18.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = { navController.navigate("home") }) {
                Text("Back to Home")
            }
        }
    }
}

@Composable
fun SplashScreen(navController: NavHostController) {
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(true) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900)
        )
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900)
        )
        delay(1200)
        navController.navigate("home") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.atriasplash),
            contentDescription = "Splash Logo",
            modifier = Modifier
                .size(220.dp)
                .graphicsLayer(
                    scaleX = scale.value,
                    scaleY = scale.value,
                    alpha = alpha.value
                )
        )
    }
}

@Composable
fun PreviousComplaintsScreen() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("complaints", Context.MODE_PRIVATE)
    var complaintsJson by remember { mutableStateOf(prefs.getString("complaints_list", "[]")) }
    val complaintsArray = try { JSONArray(complaintsJson) } catch (e: Exception) { JSONArray() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
    ) {
        // Top row with Clear button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(onClick = {
                prefs.edit().remove("complaints_list").apply()
                complaintsJson = "[]"
            }) {
                Text("Clear")
            }
        }
        if (complaintsArray.length() == 0) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No previous complaints.",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                for (i in complaintsArray.length() - 1 downTo 0) {
                    val obj = complaintsArray.getJSONObject(i)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Section: ${obj.optString("section")}", fontWeight = FontWeight.Bold, color = Color.Black)
                                val status = obj.optString("status", "pending")
                                val statusColor = if (status == "solved") Color.Green else Color.Red
                                Text(
                                    text = status.uppercase(),
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(text = "Name: ${obj.optString("name")}", color = Color.Black)
                            Text(text = "Email: ${obj.optString("email")}", color = Color.Black)
                            Text(text = "Location: ${obj.optString("location")}", color = Color.Black)
                            Text(text = "Details: ${obj.optString("details")}", color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ATR3Theme {
        val navController = rememberNavController()
        HomeScreen(navController = navController)
    }
}

fun saveComplaintLocally(context: Context, section: String, name: String, location: String, details: String, email: String) {
    val prefs = context.getSharedPreferences("complaints", Context.MODE_PRIVATE)
    val complaintsJson = prefs.getString("complaints_list", "[]")
    val complaintsArray = JSONArray(complaintsJson)
    val complaintObj = JSONObject().apply {
        put("section", section)
        put("name", name)
        put("location", location)
        put("details", details)
        put("email", email)
        put("timestamp", System.currentTimeMillis())
        put("status", "pending")
    }
    complaintsArray.put(complaintObj)
    prefs.edit().putString("complaints_list", complaintsArray.toString()).apply()
}

// Admin Login Screen
@Composable
fun AdminLoginScreen(navController: NavHostController) {
    val username = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val context = LocalContext.current
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1976D2), // Blue
                        Color(0xFF42A5F5)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🔐 Admin Login",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                )
                Spacer(modifier = Modifier.height(32.dp))
                OutlinedTextField(
                    value = username.value,
                    onValueChange = { username.value = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = password.value,
                    onValueChange = { password.value = it },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        // Hardcoded admin credentials for now
                        if (username.value == "admin" && password.value == "admin123") {
                            navController.navigate("adminDashboard")
                        } else {
                            Toast.makeText(context, "Invalid credentials!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Login")
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(
                    onClick = { navController.navigateUp() }
                ) {
                    Text("Back to Home")
                }
            }
        }
    }
}

// Admin Dashboard Screen
@Composable
fun AdminDashboardScreen(navController: NavHostController) {
    val dashboardItems = listOf(
        Pair("View All Complaints", Icons.Filled.List),
        Pair("Mark as Solved", Icons.Filled.CheckCircle),
        Pair("Check Status", Icons.Filled.Info),
        Pair("Logout", Icons.Filled.Logout)
    )
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        Text(
            text = "🛠️ Admin Dashboard",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.Black
            ),
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(dashboardItems) { (title, icon) ->
                Card(
                    modifier = Modifier
                        .height(120.dp)
                        .clickable {
                            when (title) {
                                "View All Complaints" -> navController.navigate("viewAllComplaints")
                                "Mark as Solved" -> navController.navigate("viewAllComplaints")
                                "Check Status" -> navController.navigate("checkStatus")
                                "Logout" -> navController.navigateUp()
                            }
                        },
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// View All Complaints Screen
@Composable
fun ViewAllComplaintsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("complaints", Context.MODE_PRIVATE)
    var complaintsJson by remember { mutableStateOf(prefs.getString("complaints_list", "[]")) }
    val complaintsArray = try { JSONArray(complaintsJson) } catch (e: Exception) { JSONArray() }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📋 All Complaints",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            )
            Button(onClick = { navController.navigateUp() }) {
                Text("Back")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (complaintsArray.length() == 0) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No complaints found.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.Gray
                    ),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn {
                items(complaintsArray.length()) { index ->
                    val obj = complaintsArray.getJSONObject(index)
                    val status = obj.optString("status", "pending")
                    val statusColor = if (status == "solved") Color.Green else Color.Red
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable {
                                if (status == "pending") {
                                    navController.navigate("markComplaintSolved/${index}")
                                }
                            },
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Section: ${obj.optString("section")}",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text(
                                    text = status.uppercase(),
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(text = "Name: ${obj.optString("name")}", color = Color.Black)
                            Text(text = "Email: ${obj.optString("email")}", color = Color.Black)
                            Text(text = "Location: ${obj.optString("location")}", color = Color.Black)
                            Text(text = "Details: ${obj.optString("details")}", color = Color.Black)
                            
                            if (status == "pending") {
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { navController.navigate("markComplaintSolved/${index}") },
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = Color.Green
                                    )
                                ) {
                                    Text("Mark as Solved", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Mark Complaint Solved Screen
@Composable
fun MarkComplaintSolvedScreen(complaintId: String, navController: NavHostController) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("complaints", Context.MODE_PRIVATE)
    var complaintsJson by remember { mutableStateOf(prefs.getString("complaints_list", "[]")) }
    val complaintsArray = try { JSONArray(complaintsJson) } catch (e: Exception) { JSONArray() }
    
    val index = complaintId.toIntOrNull() ?: 0
    val complaint = if (index < complaintsArray.length()) complaintsArray.getJSONObject(index) else null
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {
        Text(
            text = "✅ Mark as Solved",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (complaint != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Section: ${complaint.optString("section")}", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(text = "Name: ${complaint.optString("name")}", color = Color.Black)
                    Text(text = "Email: ${complaint.optString("email")}", color = Color.Black)
                    Text(text = "Location: ${complaint.optString("location")}", color = Color.Black)
                    Text(text = "Details: ${complaint.optString("details")}", color = Color.Black)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = {
                    // Mark as solved
                    complaint.put("status", "solved")
                    complaintsArray.put(index, complaint)
                    prefs.edit().putString("complaints_list", complaintsArray.toString()).apply()
                    
                    // Send email confirmation
                    val email = complaint.optString("email")
                    val name = complaint.optString("name")
                    val section = complaint.optString("section")
                    val details = complaint.optString("details")
                    
                    sendSolvedEmail(email, name, section, details, context)
                    
                    Toast.makeText(context, "Complaint marked as solved!", Toast.LENGTH_SHORT).show()
                    navController.navigate("viewAllComplaints") {
                        popUpTo("viewAllComplaints") { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = Color.Green
                )
            ) {
                Text("Confirm as Solved", color = Color.White)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { navController.navigateUp() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel")
            }
        } else {
            Text("Complaint not found", color = Color.Red)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.navigateUp() }) {
                Text("Back")
            }
        }
    }
}

// Check Status Screen
@Composable
fun CheckStatusScreen(navController: NavHostController) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("complaints", Context.MODE_PRIVATE)
    var complaintsJson by remember { mutableStateOf(prefs.getString("complaints_list", "[]")) }
    val complaintsArray = try { JSONArray(complaintsJson) } catch (e: Exception) { JSONArray() }
    
    val pendingCount = (0 until complaintsArray.length()).count { 
        complaintsArray.getJSONObject(it).optString("status", "pending") == "pending" 
    }
    val solvedCount = (0 until complaintsArray.length()).count { 
        complaintsArray.getJSONObject(it).optString("status", "pending") == "solved" 
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {
        Text(
            text = "📊 Status Overview",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = pendingCount.toString(),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.Red
                        )
                    )
                    Text(
                        text = "Pending",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Red
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.Green.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = solvedCount.toString(),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.Green
                        )
                    )
                    Text(
                        text = "Solved",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Green
                        )
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = { navController.navigateUp() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Dashboard")
        }
    }
}

// Principal Dashboard Screen
@Composable
fun PrincipalDashboardScreen(navController: NavHostController) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("complaints", Context.MODE_PRIVATE)
    var complaintsJson by remember { mutableStateOf(prefs.getString("complaints_list", "[]")) }
    val complaintsArray = try { JSONArray(complaintsJson) } catch (e: Exception) { JSONArray() }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {
        Text(
            text = "🧑‍💼 Principal Dashboard",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (complaintsArray.length() == 0) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No complaints found.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.Gray
                    ),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn {
                items(complaintsArray.length()) { index ->
                    val obj = complaintsArray.getJSONObject(index)
                    val status = obj.optString("status", "pending")
                    val statusColor = if (status == "solved") Color.Green else Color.Red
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Section: ${obj.optString("section")}",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text(
                                    text = status.uppercase(),
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(text = "Name: ${obj.optString("name")}", color = Color.Black)
                            Text(text = "Email: ${obj.optString("email")}", color = Color.Black)
                            Text(text = "Location: ${obj.optString("location")}", color = Color.Black)
                            Text(text = "Details: ${obj.optString("details")}", color = Color.Black)
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = { navController.navigateUp() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }
}

// Helper function to send solved email
fun sendSolvedEmail(email: String, name: String, section: String, details: String, context: Context) {
    val client = OkHttpClient()
    val json = JSONObject().apply {
        put("email", email)
        put("name", name)
        put("section", section)
        put("details", details)
    }
    
    val requestBody = json.toString().toRequestBody("application/json".toMediaTypeOrNull())
    val request = Request.Builder()
        .url("https://e3bf35033b49.ngrok-free.app/sendSolvedEmail")
        .post(requestBody)
        .build()
    
    client.newCall(request).enqueue(object : okhttp3.Callback {
        override fun onFailure(call: okhttp3.Call, e: IOException) {
            // Handle error
        }
        override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
            // Handle response
        }
    })
}