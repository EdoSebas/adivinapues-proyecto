package com.sebas.adivinapues


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    // Modelo de pregunta
    data class Pregunta(
        val categoria: String,
        val texto: String,
        val opciones: List<String>,
        val respuestaCorrecta: String
    )

    // Banco de preguntas
    private val preguntas = listOf(
        Pregunta("Cine", "¿Quién dirigió 'Titanic'?", listOf("Spielberg", "Cameron", "Nolan", "Scorsese"), "Cameron"),
        Pregunta("Historia", "¿En qué año cayó el Muro de Berlín?", listOf("1989", "1991", "1985", "1990"), "1989"),
        Pregunta("Deportes", "¿Cuántos jugadores hay en un equipo de fútbol?", listOf("9", "10", "11", "12"), "11")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var categoriaSeleccionada by remember { mutableStateOf<String?>(null) }
            var preguntaActual by remember { mutableStateOf<Pregunta?>(null) }
            var respuestaSeleccionada by remember { mutableStateOf<String?>(null) }
            var mostrarResultado by remember { mutableStateOf(false) }

            if (categoriaSeleccionada == null) {
                // Pantalla de inicio
                PantallaInicio { categoria ->
                    categoriaSeleccionada = categoria
                    preguntaActual = preguntas.filter { it.categoria == categoria }.randomOrNull()
                    respuestaSeleccionada = null
                    mostrarResultado = false
                }
            } else if (preguntaActual != null && !mostrarResultado) {
                // Pantalla de pregunta
                PantallaPregunta(preguntaActual!!) { respuesta ->
                    respuestaSeleccionada = respuesta
                    mostrarResultado = true
                }
            } else if (mostrarResultado) {
                // Pantalla de resultado
                val esCorrecta = respuestaSeleccionada == preguntaActual?.respuestaCorrecta
                PantallaResultado(esCorrecta) {
                    categoriaSeleccionada = null
                    preguntaActual = null
                    respuestaSeleccionada = null
                    mostrarResultado = false
                }
            }
        }
    }
}

@Composable
fun PantallaInicio(onCategoriaSeleccionada: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🎯 AdivinaPues", fontSize = 32.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onCategoriaSeleccionada("Cine") }) { Text("🎬 Cine") }
        Button(onClick = { onCategoriaSeleccionada("Historia") }) { Text("📜 Historia") }
        Button(onClick = { onCategoriaSeleccionada("Deportes") }) { Text("⚽ Deportes") }
    }
}

@Composable
fun PantallaPregunta(pregunta: MainActivity.Pregunta, onRespuestaSeleccionada: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(pregunta.texto, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(16.dp))
        pregunta.opciones.forEach { opcion ->
            Button(onClick = { onRespuestaSeleccionada(opcion) }, modifier = Modifier.padding(4.dp)) {
                Text(opcion)
            }
        }
    }
}

@Composable
fun PantallaResultado(esCorrecta: Boolean, onVolver: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            if (esCorrecta) "✅ ¡Correcto!" else "❌ Incorrecto",
            fontSize = 28.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onVolver) {
            Text("Volver al inicio")
        }
    }
}