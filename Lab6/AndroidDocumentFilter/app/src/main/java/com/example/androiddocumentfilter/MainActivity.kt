package com.example.androiddocumentfilter

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.androiddocumentfilter.ui.theme.AndroidDocumentFilterTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val isOpenCvLoaded = OpenCvManager.init()
        
        enableEdgeToEdge()
        setContent {
            AndroidDocumentFilterTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (!isOpenCvLoaded) {
                        OpenCvErrorScreen(modifier = Modifier.padding(innerPadding))
                    } else {
                        MainContent(
                            modifier = Modifier.padding(innerPadding),
                            onCreatePhotoUri = { createPhotoUri() }
                        )
                    }
                }
            }
        }
    }

    private fun createPhotoUri(): Uri {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val file = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
        return FileProvider.getUriForFile(this, "${packageName}.provider", file)
    }
}

@Composable
fun OpenCvErrorScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("OpenCV Load Failed!", color = MaterialTheme.colorScheme.error)
    }
}

@Composable
fun MainContent(modifier: Modifier = Modifier, onCreatePhotoUri: () -> Uri) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Processors
    val shadowProcessor = remember { ShadowRemovalProcessor() }
    val recognitionProcessor = remember { FaceRecognitionProcessor(context) }

    // UI State
    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var resultBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var statusText by remember { mutableStateOf("Ready") }
    var isProcessing by remember { mutableStateOf(false) }
    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var hasTemplate by remember { mutableStateOf(recognitionProcessor.hasRegisteredFace()) }
    var lastOpPrefix by remember { mutableStateOf("result") }

    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.CAMERA] == false) {
            Toast.makeText(context, "Camera permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    val handleUri = { uri: Uri ->
        scope.launch {
            isProcessing = true
            statusText = "Loading image..."
            originalBitmap = ImageUtils.loadBitmapFromUri(context, uri)
            resultBitmap = null
            statusText = if (originalBitmap != null) "Image ready" else "Load failed"
            isProcessing = false
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { it?.let { handleUri(it) } }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { if (it) currentPhotoUri?.let { uri -> handleUri(uri) } }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Lab 6: Document & Recognition", style = MaterialTheme.typography.headlineSmall)
        
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Status: $statusText", style = MaterialTheme.typography.bodyMedium)
                Text("Registered: ${if (hasTemplate) "Yes" else "No"}", style = MaterialTheme.typography.labelSmall)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ImageBox("Original", originalBitmap, Modifier.weight(1f))
            ImageBox("Result", resultBitmap, Modifier.weight(1f))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { galleryLauncher.launch("image/*") }, enabled = !isProcessing, modifier = Modifier.weight(1f)) { Text("Gallery") }
            Button(
                onClick = { 
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        val uri = onCreatePhotoUri(); currentPhotoUri = uri; cameraLauncher.launch(uri)
                    } else {
                        permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                    }
                }, 
                enabled = !isProcessing, 
                modifier = Modifier.weight(1f)
            ) { Text("Camera") }
        }

        HorizontalDivider()

        // --- OpenCV Document Actions ---
        Button(
            onClick = {
                originalBitmap?.let {
                    isProcessing = true; statusText = "Removing shadow..."
                    shadowProcessor.removeShadow(it, 0.85, 
                        onSuccess = { res -> 
                            resultBitmap = res
                            statusText = "Shadow removed"
                            lastOpPrefix = "shadow_removed"
                            isProcessing = false 
                        },
                        onError = { e -> statusText = "Error: ${e.message}"; isProcessing = false }
                    )
                }
            },
            enabled = !isProcessing && originalBitmap != null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Remove Document Shadow") }

        // --- Face Recognition Actions ---
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    originalBitmap?.let {
                        isProcessing = true; statusText = "Registering face..."
                        recognitionProcessor.registerFace(it,
                            onSuccess = { hasTemplate = true; statusText = "Face registered"; isProcessing = false },
                            onError = { msg -> statusText = msg; isProcessing = false }
                        )
                    }
                },
                enabled = !isProcessing && originalBitmap != null,
                modifier = Modifier.weight(1f)
            ) { Text("Register Face") }

            Button(
                onClick = {
                    originalBitmap?.let {
                        isProcessing = true; statusText = "Recognizing..."
                        recognitionProcessor.recognizeFace(it,
                            onResult = { res, label, dist ->
                                resultBitmap = res
                                statusText = "Result: $label (Dist: ${"%.2f".format(dist)})"
                                lastOpPrefix = "face_detected"
                                isProcessing = false
                            },
                            onError = { msg -> statusText = msg; isProcessing = false }
                        )
                    }
                },
                enabled = !isProcessing && originalBitmap != null && hasTemplate,
                modifier = Modifier.weight(1f)
            ) { Text("Recognize") }
        }

        // --- Save Result Button ---
        Button(
            onClick = {
                resultBitmap?.let { bitmap ->
                    scope.launch {
                        isProcessing = true
                        statusText = "Saving to gallery..."
                        val savedUri = withContext(Dispatchers.IO) {
                            ImageUtils.saveBitmapToGallery(context, bitmap, lastOpPrefix)
                        }
                        if (savedUri != null) {
                            Toast.makeText(context, "Saved to Pictures/Lab6OpenCV", Toast.LENGTH_LONG).show()
                            statusText = "Saved successfully"
                        } else {
                            statusText = "Save failed"
                        }
                        isProcessing = false
                    }
                }
            },
            enabled = !isProcessing && resultBitmap != null,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
        ) {
            Text("Save Result Image")
        }

        OutlinedButton(
            onClick = { originalBitmap = null; resultBitmap = null; statusText = "Ready" },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Reset") }

        if (hasTemplate) {
            TextButton(onClick = { recognitionProcessor.clearRegisteredFace(); hasTemplate = false; statusText = "Template cleared" }) {
                Text("Clear Registered Face", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun ImageBox(label: String, bitmap: Bitmap?, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Surface(modifier = Modifier.aspectRatio(1f).padding(top = 4.dp), shape = MaterialTheme.shapes.medium, tonalElevation = 1.dp) {
            if (bitmap != null) Image(bitmap.asImageBitmap(), null, contentScale = ContentScale.Fit)
            else Box(contentAlignment = Alignment.Center) { Text("Empty", style = MaterialTheme.typography.bodySmall) }
        }
    }
}
