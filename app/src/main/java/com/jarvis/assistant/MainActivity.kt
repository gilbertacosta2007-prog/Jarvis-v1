package com.jarvis.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val GEMINI_MODEL = "gemini-3.8-flash"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JarvisScreen() }
    }
}

@Composable
private fun JarvisScreen() {
    val context = LocalContext.current
    val keyStore = remember { SecureApiKeyStore(context) }
    val background = Color(0xFF050B14)
    val cyan = Color(0xFF54E7FF)
    var prompt by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("Sistemas en espera. Configura tu clave de Gemini para iniciar.") }
    var busy by remember { mutableStateOf(false) }
    var hasApiKey by remember { mutableStateOf(keyStore.hasKey()) }
    var showSettings by remember { mutableStateOf(false) }
    var apiKeyInput by remember { mutableStateOf("") }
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
                Box(
                    modifier = Modifier.size(126.dp).border(2.dp, cyan.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.size(92.dp).background(
                            Brush.radialGradient(listOf(Color(0xFF2BDFFF), Color(0xFF07506D), Color(0xFF071521))),
                            CircleShape
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("J", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Light)
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    if (hasApiKey) "GEMINI CONFIGURADO" else "FALTA CONFIGURAR GEMINI",
                    color = if (hasApiKey) Color(0xFF70F0B0) else Color(0xFFFFC36B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = { apiKeyInput = ""; showSettings = true }) {
                    Text("CONFIGURAR CLAVE API", color = cyan)
                }
                Spacer(Modifier.height(12.dp))
                Text("CONSULTAR A JARVIS", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Escribe tu mensaje") },
                    placeholder = { Text("Hola, JARVIS...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Button(
                    enabled = !busy && prompt.isNotBlank() && hasApiKey,
                    onClick = {
                        val message = prompt.trim()
                        busy = true
                        prompt = ""
                        answer = "Conectando directamente con Google Gemini..."
                        scope.launch {
                            answer = withContext(Dispatchers.IO) {
                                runCatching {
                                    val key = keyStore.readApiKey()
                                        ?: throw IllegalStateException("Configura primero tu clave API.")
                                    askGemini(message, key)
                                }.getOrElse { it.message ?: "No se pudo completar la solicitud." }
                            }
                            busy = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (busy) "CONSULTANDO..." else "ENVIAR")
                }
                Spacer(Modifier.height(14.dp))
                Surface(color = Color(0xFF102333), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(answer, color = Color(0xFFD7EAF4), modifier = Modifier.padding(16.dp), fontSize = 14.sp)
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    "Conexión directa con Google Gemini. La clave se cifra en este dispositivo mediante Android Keystore.",
                    color = Color(0xFF8CAFC0), fontSize = 11.sp
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false; apiKeyInput = "" },
            title = { Text("Configuración de Gemini") },
            text = {
                Column {
                    Text("Introduce tu clave API. Se guardará cifrada en este teléfono y no se enviará a Cloudflare ni se incluirá en el APK.")
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = { apiKeyInput = it },
                        label = { Text("Clave API de Gemini") },
                        placeholder = { Text("Pega aquí tu clave") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (hasApiKey) {
                        Spacer(Modifier.height(8.dp))
                        Text("Ya hay una clave guardada. Déjala en blanco para conservarla.", fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (apiKeyInput.isNotBlank()) {
                        runCatching { keyStore.saveApiKey(apiKeyInput) }
                            .onSuccess {
                                hasApiKey = true
                                answer = "Clave guardada de forma cifrada. JARVIS está listo para probar Gemini."
                                showSettings = false
                                apiKeyInput = ""
                            }
                            .onFailure { answer = "No se pudo guardar la clave: ${it.message}" }
                    } else {
                        showSettings = false
                    }
                }) { Text("GUARDAR") }
            },
            dismissButton = {
                Row {
                    if (hasApiKey) {
                        TextButton(onClick = {
                            keyStore.clearApiKey()
                            hasApiKey = false
                            apiKeyInput = ""
                            answer = "Clave eliminada del almacenamiento local."
                            showSettings = false
                        }) { Text("ELIMINAR") }
                    }
                    TextButton(onClick = { showSettings = false; apiKeyInput = "" }) { Text("CANCELAR") }
                }
            }
        )
    }
}

private fun askGemini(message: String, apiKey: String): String {
    val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$GEMINI_MODEL:generateContent"
    val connection = URL(endpoint).openConnection() as HttpURLConnection
    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 15000
        connection.readTimeout = 60000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        connection.setRequestProperty("x-goog-api-key", apiKey)

        val parts = JSONArray().put(JSONObject().put("text", message))
        val contents = JSONArray().put(JSONObject().put("role", "user").put("parts", parts))
        val systemInstruction = JSONObject().put(
            "parts",
            JSONArray().put(
                JSONObject().put(
                    "text",
                    "Eres JARVIS, un asistente personal de IA. Responde en español salvo que te pidan otro idioma. Mantén un tono formal, elegante, claro y profesional. Sé útil y honesto sobre tus capacidades."
                )
            )
        )
        val payload = JSONObject()
            .put("systemInstruction", systemInstruction)
            .put("contents", contents)
            .put("generationConfig", JSONObject().put("temperature", 0.7).put("maxOutputTokens", 1024))

        connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }

        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        val json = runCatching { JSONObject(body) }.getOrElse {
            throw IllegalStateException("Google devolvió una respuesta no válida (HTTP $status).")
        }

        if (status !in 200..299) {
            val detail = json.optJSONObject("error")?.optString("message")
                ?.takeIf { it.isNotBlank() } ?: "Error HTTP $status"
            throw IllegalStateException("Gemini rechazó la solicitud (HTTP $status): $detail")
        }

        val candidates = json.optJSONArray("candidates")
        val candidate = candidates?.optJSONObject(0)
        val responseParts = candidate?.optJSONObject("content")?.optJSONArray("parts")
        val reply = buildString {
            if (responseParts != null) {
                for (i in 0 until responseParts.length()) {
                    val part = responseParts.optJSONObject(i)
                    val text = part?.optString("text").orEmpty()
                    if (text.isNotBlank()) {
                        if (isNotEmpty()) append("\n")
                        append(text)
                    }
                }
            }
        }
        return reply.takeIf { it.isNotBlank() }
            ?: "Gemini no devolvió texto. Puede que la respuesta haya sido bloqueada o que no hubiera contenido disponible."
    } finally {
        connection.disconnect()
    }
}
