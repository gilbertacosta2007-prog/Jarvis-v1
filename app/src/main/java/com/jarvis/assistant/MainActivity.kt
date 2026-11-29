package com.jarvis.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JarvisScreen()
        }
    }
}

@Composable
private fun JarvisScreen() {
    val background = Color(0xFF050B14)
    val cyan = Color(0xFF54E7FF)

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0B1C2B), background, Color(0xFF02060C))
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "J.A.R.V.I.S.",
                    color = cyan,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 5.sp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "ASISTENTE PERSONAL",
                    color = Color(0xFF8CAFC0),
                    fontSize = 11.sp,
                    letterSpacing = 3.sp
                )
                Spacer(Modifier.height(54.dp))
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .border(2.dp, cyan.copy(alpha = 0.7f), CircleShape)
                        .padding(12.dp)
                        .border(1.dp, Color(0xFF268BAA), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(118.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFF2BDFFF), Color(0xFF07506D), Color(0xFF071521))
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("J", color = Color.White, fontSize = 58.sp, fontWeight = FontWeight.Light)
                    }
                }
                Spacer(Modifier.height(44.dp))
                Text(
                    text = "SISTEMA INICIALIZADO",
                    color = Color(0xFF70F0B0),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Interfaz base lista. Módulos de voz e inteligencia pendientes.",
                    color = Color(0xFF9BB0C0),
                    fontSize = 13.sp
                )
            }
        }
    }
}
