package com.jarvis.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.border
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

class MainActivity : ComponentActivity() {
    private val settings by lazy { ApiSettingsStore(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JarvisScreen(
                initialUrl = settings.baseUrl(),
                initialKey = settings.apiKey(),
                onSave = { url, key -> settings.save(url, key) }
            )
        }
    }
}

@Composable
private fun JarvisScreen(
    initialUrl: String,
    initialKey: String,
    onSave: (String, String) -> Unit
) {
    val background = Color(0xFF050B14)
    val cyan = Color(0xFF54E7FF)
    var baseUrl by remember { mutableStateOf(initialUrl) }
    var apiKey by remember { mutableStateOf(initialKey) }
    var model by remember { mutableStateOf("auto") }
    var prompt by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("Motor de IA preparado. Configura tu servidor FreeLLMAPI para comenzar.") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF0B1C2B), background, Color(0xFF02060C))))
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(18.dp))
                Text("J.A.R.V.I.S.", color = cyan, fontSize = 29.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
                Text("ASISTENTE PERSONAL", color = Color(0xFF8CAFC0), fontSize = 11.sp, letterSpacing = 3.sp)
                Spacer(Modifier.height(25.dp))
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.size(126.dp).border(2.dp, cyan.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.size(92.dp).background(
                            Brush.radialGradient(listOf(Color(0xFF2BDFFF), Color(0xFF07506D), Color(0xFF071521))),
                            CircleShape
                        ),
                        contentAlignment = Alignment.Center
                    ) { Text("J", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Light) }
                }
                Spacer(Modifier.height(24.dp))
                Text("MOTOR MULTIMODELO", color = Color(0xFF70F0B0), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
                Spacer(Modifier.height(18.dp))
                Text("Conexión FreeLLMAPI", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = baseUrl, onValueChange = { baseUrl = it },
                    label = { Text("Dirección del servidor (Base URL)") },
                    placeholder = { Text("http://127.0.0.1:3001/v1") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = apiKey, onValueChange = { apiKey = it },
                    label = { Text("Clave unificada de FreeLLMAPI") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = model, onValueChange = { model = it },
                    label = { Text("Modelo") },
                    supportingText = { Text("Usa auto para que FreeLLMAPI elija y cambie de proveedor.") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSave(baseUrl.trim(), apiKey.trim()); answer = "Configuración guardada de forma cifrada en este dispositivo." },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Guardar conexión") }
                Spacer(Modifier.height(20.dp))
                Text("CONSULTAR A JARVIS", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = prompt, onValueChange = { prompt = it },
                    label = { Text("Escribe tu mensaje") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
                Button(
                    enabled = !busy && prompt.isNotBlank() && baseUrl.isNotBlank() && apiKey.isNotBlank(),
                    onClick = {
                        busy = true
                        answer = "Conectando con el router de modelos..."
                        scope.launch {
                            answer = withContext(Dispatchers.IO) {
                                runCatching { askFreeLlmApi(baseUrl, apiKey, model, prompt) }
                                    .getOrElse { "No se pudo conectar: ${it.message ?: "error desconocido"}" }
                            }
                            busy = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (busy) "CONSULTANDO..." else "ENVIAR") }
                Spacer(Modifier.height(12.dp))
                Surface(color = Color(0xFF102333), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(answer, color = Color(0xFFD7EAF4), modifier = Modifier.padding(16.dp), fontSize = 14.sp)
                }
                Spacer(Modifier.height(24.dp))
                Text("El servidor FreeLLMAPI debe estar instalado y encendido. La app no contiene claves de proveedores.", color = Color(0xFF8CAFC0), fontSize = 11.sp)
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

private fun askFreeLlmApi(baseUrl: String, apiKey: String, model: String, prompt: String): String {
    val endpoint = baseUrl.trim().trimEnd('/') + "/chat/completions"
    val connection = URL(endpoint).openConnection() as HttpURLConnection
    connection.requestMethod = "POST"
    connection.connectTimeout = 15000
    connection.readTimeout = 60000
    connection.doOutput = true
    connection.setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
    connection.setRequestProperty("Content-Type", "application/json")
    val payload = JSONObject()
        .put("model", model.trim().ifBlank { "auto" })
        .put("messages", org.json.JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
    connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
    val status = connection.responseCode
    val stream = if (status in 200..299) connection.inputStream else connection.errorStream
    val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
    connection.disconnect()
    if (status !in 200..299) {
        val message = runCatching { JSONObject(body).optString("error", body) }.getOrDefault(body)
        throw IllegalStateException("HTTP $status: $message")
    }
    val json = JSONObject(body)
    return json.optJSONArray("choices")?.optJSONObject(0)
        ?.optJSONObject("message")?.optString("content")
        ?.takeIf { it.isNotBlank() } ?: "El servidor respondió, pero no devolvió texto."
}
