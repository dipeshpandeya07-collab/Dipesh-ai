package com.dipesh.aiassistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

private val Night = Color(0xFF080B16)
private val Panel = Color(0xFF121A2B)
private val Cyan = Color(0xFF55E6F2)
private val Violet = Color(0xFF9B8CFF)
private val Muted = Color(0xFF9AA8C2)

class MainActivity : ComponentActivity() {
    private var speechText by mutableStateOf("")
    private var cameraBitmap by mutableStateOf<Bitmap?>(null)
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
            }
        }

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Cyan,
                    secondary = Violet,
                    background = Night,
                    surface = Panel,
                    onPrimary = Night,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                AssistantScreen(
                    onSpeak = { text -> tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "dipesh-ai-reply") },
                    onSpeechResult = { speechText = it },
                    speechText = speechText,
                    onClearSpeech = { speechText = "" },
                    cameraBitmap = cameraBitmap,
                    onCameraResult = { cameraBitmap = it }
                )
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}

private data class ChatMessage(val text: String, val fromUser: Boolean)

@Composable
private fun AssistantScreen(
    onSpeak: (String) -> Unit,
    onSpeechResult: (String) -> Unit,
    speechText: String,
    onClearSpeech: () -> Unit,
    cameraBitmap: Bitmap?,
    onCameraResult: (Bitmap?) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val messages = remember {
        mutableStateListOf(
            ChatMessage("Hello! I'm Dipesh AI. Ask me something, use your voice, or open the camera when you grant permission.", false)
        )
    }
    var input by remember { mutableStateOf("") }
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            onSpeechResult(spoken)
            input = spoken
        }
    }

    val micPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Dipesh AI")
            }
            runCatching { speechLauncher.launch(intent) }
                .onFailure { permissionMessage = "Speech recognition is not available on this device." }
        } else {
            permissionMessage = "Microphone permission was not granted."
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        onCameraResult(bitmap)
        if (bitmap != null) permissionMessage = "Camera capture complete. The preview stays on this device."
    }

    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) cameraLauncher.launch(null)
        else permissionMessage = "Camera permission was not granted."
    }

    LaunchedEffect(speechText) {
        if (speechText.isNotBlank()) input = speechText
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF111A31), Night, Color(0xFF090D1B))))
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Cyan, Violet))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "Dipesh AI", tint = Night, modifier = Modifier.size(25.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("DIPESH AI", fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("PERSONAL ASSISTANT  •  READY", fontSize = 9.sp, color = Cyan, letterSpacing = 1.2.sp)
            }
            Icon(Icons.Default.SmartToy, contentDescription = null, tint = Violet, modifier = Modifier.size(26.dp))
        }

        Spacer(Modifier.height(22.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17243C))
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("●  SYSTEM ONLINE  /  LOCAL MODE", color = Cyan, fontSize = 10.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Text("Your AI command center", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("CHAT  /  VOICE  /  VISION", color = Violet, fontSize = 12.sp, letterSpacing = 1.sp)
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { message ->
                MessageBubble(message)
            }
            if (cameraBitmap != null) {
                item {
                    Image(
                        bitmap = cameraBitmap.asImageBitmap(),
                        contentDescription = "Captured camera preview",
                        modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(18.dp))
                    )
                }
            }
        }

        if (permissionMessage != null) {
            Text(permissionMessage.orEmpty(), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(vertical = 5.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = {
                    permissionMessage = null
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Dipesh AI")
                        }
                        runCatching { speechLauncher.launch(intent) }
                            .onFailure { permissionMessage = "Speech recognition is not available." }
                    } else {
                        micPermission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = Cyan)
            }
            IconButton(
                onClick = {
                    permissionMessage = null
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        cameraLauncher.launch(null)
                    } else {
                        cameraPermission.launch(Manifest.permission.CAMERA)
                    }
                }
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Open camera", tint = Violet)
            }
            Row(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(24.dp)).background(Panel).padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                    singleLine = true,
                    decorationBox = { inner ->
                        Box {
                            if (input.isEmpty()) Text("Message Dipesh AI...", color = Muted, fontSize = 13.sp)
                            inner()
                        }
                    }
                )
                IconButton(
                    onClick = {
                        val question = input.trim()
                        if (question.isNotEmpty()) {
                            messages.add(ChatMessage(question, true))
                            val reply = demoReply(question)
                            messages.add(ChatMessage(reply, false))
                            input = ""
                            onClearSpeech()
                            onSpeak(reply)
                        }
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send message", tint = Cyan)
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            "VOICE AND CAMERA RUN ONLY AFTER YOU GRANT PERMISSION",
            modifier = Modifier.fillMaxWidth(),
            color = Muted,
            fontSize = 8.sp,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (message.fromUser) Color(0xFF263B5A) else Panel,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.fromUser) 18.dp else 5.dp,
                bottomEnd = if (message.fromUser) 5.dp else 18.dp
            )
        ) {
            Text(
                message.text,
                modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp),
                color = Color.White,
                fontSize = 14.sp
            )
        }
    }
}

private fun demoReply(question: String): String {
    val normalized = question.lowercase(Locale.ROOT)
    return when {
        normalized.contains("hello") || normalized == "hi" || normalized.contains("namaste") ->
            "Hello! Great to hear from you. What would you like to explore today?"
        normalized.contains("your name") || normalized.contains("who are you") ->
            "I'm Dipesh AI Assistant. This starter app has chat, voice input, spoken replies, and permission-based camera capture."
        normalized.contains("time") ->
            "I can help with that once a live AI service is connected. This starter version works locally and does not call an AI API yet."
        else ->
            "Message received: \"$question\". I'm currently running in demo mode. Connect a trusted AI backend to enable intelligent answers."
    }
}
