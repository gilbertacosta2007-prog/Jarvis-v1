package com.jarvis.assistant

import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.provider.Settings
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Small on-device command set. These commands do not contact Gemini or use the network.
 * Returns null when the request is not one of the supported local commands.
 */
object OfflineAssistant {
    fun handle(context: Context, rawCommand: String): String? {
        val command = normalize(rawCommand)

        if (matches(command, "hora", "que hora", "dime la hora", "hora actual")) {
            return "Son las ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}."
        }

        if (matches(command, "fecha", "que fecha", "fecha de hoy", "que dia es hoy", "dia de hoy")) {
            val date = SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy", Locale("es", "ES"))
                .format(Date())
            return "Hoy es $date."
        }

        if (command.contains("bateria") || command.contains("porcentaje de carga")) {
            val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            val level = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            return if (level in 0..100) "La batería está al $level%." else "No pude consultar el nivel de batería."
        }

        if (command.contains("abre ajustes") || command.contains("abre configuracion") ||
            command == "ajustes" || command == "configuracion") {
            return openSettings(context, Settings.ACTION_SETTINGS, "Ajustes")
        }

        if (command.contains("abre wifi") || command.contains("configura wifi") ||
            command.contains("ajustes de wifi")) {
            return openSettings(context, Settings.ACTION_WIFI_SETTINGS, "Ajustes de Wi-Fi")
        }

        if (command.contains("abre bluetooth") || command.contains("ajustes de bluetooth")) {
            return openSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS, "Ajustes de Bluetooth")
        }

        if (command.contains("abre pantalla") || command.contains("ajustes de pantalla")) {
            return openSettings(context, Settings.ACTION_DISPLAY_SETTINGS, "Ajustes de pantalla")
        }

        val expression = extractExpression(command)
        if (expression != null) {
            return runCatching {
                val value = ArithmeticParser(expression).parse()
                "El resultado es ${formatNumber(value)}."
            }.getOrElse { "No pude resolver esa operación. Prueba, por ejemplo: «calcula 25 por 4»." }
        }

        return null
    }

    private fun openSettings(context: Context, action: String, label: String): String {
        return runCatching {
            val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            "Abriendo $label. Esta acción se ejecuta directamente en el teléfono, sin Gemini."
        }.getOrElse { "No pude abrir $label en este dispositivo." }
    }

    private fun matches(command: String, vararg phrases: String): Boolean =
        phrases.any { command == it || command.startsWith("$it ") }

    private fun extractExpression(command: String): String? {
        var value = command
        val prefixes = listOf("cuanto es ", "cuanto da ", "calcula ", "resuelve ")
        val prefix = prefixes.firstOrNull { value.startsWith(it) }
        if (prefix != null) value = value.removePrefix(prefix)
        else if (!value.firstOrNull().let { it?.isDigit() == true || it == '(' || it == '-' }) return null

        value = value
            .replace(" multiplicado por ", "*")
            .replace(" dividido entre ", "/")
            .replace(" por ", "*")
            .replace(" entre ", "/")
            .replace(" mas ", "+")
            .replace(" menos ", "-")
            .replace(" x ", "*")
            .replace(',', '.')
            .replace(" ", "")

        return value.takeIf { it.isNotBlank() && it.any(Char::isDigit) &&
            it.all { ch -> ch.isDigit() || ch in "+-*/()." } }
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")
            .trim()

    private fun formatNumber(value: Double): String {
        if (value.isFinite() && value == value.toLong().toDouble()) return value.toLong().toString()
        return String.format(Locale.getDefault(), "%.4f", value)
            .trimEnd('0')
            .trimEnd('.', ',')
    }

    private class ArithmeticParser(private val input: String) {
        private var position = 0

        fun parse(): Double {
            val result = expression()
            if (position != input.length || !result.isFinite()) error("Operación no válida")
            return result
        }

        private fun expression(): Double {
            var value = term()
            while (position < input.length) {
                value = when (input[position]) {
                    '+' -> { position++; value + term() }
                    '-' -> { position++; value - term() }
                    else -> return value
                }
            }
            return value
        }

        private fun term(): Double {
            var value = factor()
            while (position < input.length) {
                value = when (input[position]) {
                    '*' -> { position++; value * factor() }
                    '/' -> {
                        position++
                        val divisor = factor()
                        if (divisor == 0.0) error("No se puede dividir entre cero")
                        value / divisor
                    }
                    else -> return value
                }
            }
            return value
        }

        private fun factor(): Double {
            if (position >= input.length) error("Falta un número")
            if (input[position] == '+') { position++; return factor() }
            if (input[position] == '-') { position++; return -factor() }
            if (input[position] == '(') {
                position++
                val value = expression()
                if (position >= input.length || input[position] != ')') error("Paréntesis incompletos")
                position++
                return value
            }
            val start = position
            while (position < input.length && (input[position].isDigit() || input[position] == '.')) position++
            if (start == position) error("Se esperaba un número")
            return input.substring(start, position).toDouble()
        }
    }
}
