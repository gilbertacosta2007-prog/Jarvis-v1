package com.jarvis.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val JARVIS_WORKER_URL = "https://jarvis-v1.gilbertacosta2007.workers.dev/"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JarvisScreen() }
    }
}

@Composable
private fun JarvisScreen() {
    val background = Color(0xFF050B14)
    val cyan = Color(0xFF54E7FF)
    var prompt by remember { mutableStateOf("") }
    var answer by remember {
        mutableStateOf("Sistemas en espera. La conexión segura con JARVIS AI está preparada.")
    }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0B1C2B), background, Color(0xFF02060C))
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(18.dp))
                Text(
                    "J.A.R.V.I.S.",
                    color = cyan,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 5.sp
                )
                Text(
                    "ASISTENTE PERSONAL",
                    color = Color(0xFF8CAFC0),
                    fontSize = 11.sp,
                    letterSpacing = 3.sp
                )
                Spacer(Modifier.height(25.dp))
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .size(126.dp)
                        .border(2.dp, cyan.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .size(92.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(0xFF2BDFFF),
                                        Color(0xFF07506D),
                                        Color(0xFF071521)
                                    )
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "J",
                            color = Color.White,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Light
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    "SISTEMA DE INTELIGENCIA ACTIVO",
                    color = Color(0xFF70F0B0),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(22.dp))
                Text(
                    "CONSULTAR A JARVIS",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Escribe tu mensaje") },
                    placeholder = { Text("Hola, JARVIS...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Button(
                    enabled = !busy && prompt.isNotBlank(),
                    onClick = {
                        val message = prompt.trim()
                        busy = true
                        prompt = ""
                        answer = "Estableciendo conexión segura con Gemini..."
                        scope.launch {
                            answer = withContext(Dispatchers.IO) {
                                runCatching { askJarvis(message) }
                                    .getOrElse {
                                        "No se pudo completar la solicitud: ${it.message ?: "error desconocido"}"
                                    }
                            }
                            busy = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (busy) "CONSULTANDO..." else "ENVIAR")
                }
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = Color(0xFF102333),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        answer,
                        color = Color(0xFFD7EAF4),
                        modifier = Modifier.padding(16.dp),
                        fontSize = 14.sp
                    )
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    "Conexión mediante Cloudflare Worker. La clave de Gemini permanece en el servidor y no se guarda en esta aplicación.",
                    color = Color(0xFF8CAFC0),
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

private fun askJarvis(message: String): String {
    val connection = (URL(JARVIS_WORKER_URL).openConnection() as HttpURLConnection)
    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 15000
        connection.readTimeout = 35000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")

        val payload = JSONObject().put("message", message)
        connection.outputStream.use {
            it.write(payload.toString().toByteArray(Charsets.UTF_8))
        }

        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        val json = runCatching { JSONObject(body) }.getOrElse {
            throw IllegalStateException("El servidor devolvió una respuesta no válida (HTTP $status).")
        }

        if (status !in 200..299) {
            val error = json.optString("error", "Error HTTP $status")
            val diagnostic = json.optJSONObject("diagnostic")
            val detail = diagnostic?.optString("message")?.takeIf { it.isNotBlank() }
            throw IllegalStateException(
                if (detail != null) "$error Detalle: $detail" else error
            )
        }

        if (!json.optBoolean("ok", false)) {
            throw IllegalStateException(json.optString("error", "Respuesta inesperada del servidor."))
        }

        return json.optString("reply")
            .takeIf { it.isNotBlank() }
            ?: "Gemini respondió, pero no devolvió texto."
    } finally {
        connection.disconnect()
    }
}
