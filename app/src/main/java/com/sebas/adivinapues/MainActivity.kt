package com.sebas.adivinapues

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    data class Pregunta(
        val categoria: String,
        val texto: String,
        val opciones: List<String>,
        val respuestaCorrecta: String
    )

    // Banco de preguntas ampliado (5 preguntas por categoría)
    private val preguntas = listOf(
        // Cine (5 preguntas)
        Pregunta("Cine", "¿Quién dirigió 'El Padrino'?", listOf("Martin Scorsese", "Francis Ford Coppola", "Steven Spielberg", "Quentin Tarantino"), "Francis Ford Coppola"),
        Pregunta("Cine", "¿Qué actor interpretó a Jack Sparrow en 'Piratas del Caribe'?", listOf("Johnny Depp", "Orlando Bloom", "Leonardo DiCaprio", "Brad Pitt"), "Johnny Depp"),
        Pregunta("Cine", "¿En qué año se estrenó 'Star Wars: Una Nueva Esperanza'?", listOf("1977", "1980", "1983", "1975"), "1977"),
        Pregunta("Cine", "¿Qué película ganó el Oscar a Mejor Película en 1994?", listOf("Forrest Gump", "Pulp Fiction", "El Rey León", "Titanic"), "Forrest Gump"),
        Pregunta("Cine", "¿Quién interpretó a Neo en 'Matrix'?", listOf("Keanu Reeves", "Brad Pitt", "Tom Cruise", "Will Smith"), "Keanu Reeves"),

        // Historia (5 preguntas)
        Pregunta("Historia", "¿En qué año comenzó la Segunda Guerra Mundial?", listOf("1939", "1941", "1938", "1940"), "1939"),
        Pregunta("Historia", "¿Quién fue el primer presidente de Estados Unidos?", listOf("Thomas Jefferson", "George Washington", "John Adams", "Abraham Lincoln"), "George Washington"),
        Pregunta("Historia", "¿Qué civilización construyó las pirámides de Giza?", listOf("Griegos", "Romanos", "Egipcios", "Persas"), "Egipcios"),
        Pregunta("Historia", "¿En qué año se descubrió América?", listOf("1492", "1502", "1489", "1510"), "1492"),
        Pregunta("Historia", "¿Quién pintó 'La última cena'?", listOf("Miguel Ángel", "Leonardo da Vinci", "Rafael", "Donatello"), "Leonardo da Vinci"),

        // Fútbol (5 preguntas)
        Pregunta("Fútbol", "¿Qué país ganó el Mundial de Fútbol en 2018?", listOf("Alemania", "Brasil", "Francia", "España"), "Francia"),
        Pregunta("Fútbol", "¿Cuántos jugadores hay en un equipo de fútbol en el campo?", listOf("9", "10", "11", "12"), "11"),
        Pregunta("Fútbol", "¿Quién ganó más Balones de Oro?", listOf("Cristiano Ronaldo", "Lionel Messi", "Pelé", "Maradona"), "Lionel Messi"),
        Pregunta("Fútbol", "¿En qué club jugó la mayor parte de su carrera Pelé?", listOf("Flamengo", "Santos", "Corinthians", "São Paulo"), "Santos"),
        Pregunta("Fútbol", "¿Cuál es el club con más Champions League ganadas?", listOf("Barcelona", "AC Milan", "Real Madrid", "Liverpool"), "Real Madrid"),

        // Geografía (5 preguntas)
        Pregunta("Geografía", "¿Cuál es el río más largo del mundo?", listOf("Amazonas", "Nilo", "Yangtsé", "Misisipi"), "Amazonas"),
        Pregunta("Geografía", "¿Cuál es la capital de Australia?", listOf("Sídney", "Melbourne", "Canberra", "Brisbane"), "Canberra"),
        Pregunta("Geografía", "¿Qué montaña es la más alta del mundo?", listOf("K2", "Everest", "Kilimanjaro", "Aconcagua"), "Everest"),
        Pregunta("Geografía", "¿En qué continente se encuentra el desierto del Sahara?", listOf("Asia", "África", "América", "Australia"), "África"),
        Pregunta("Geografía", "¿Qué país tiene forma de bota?", listOf("España", "Portugal", "Italia", "Grecia"), "Italia")
    )

    private val primaryColor = Color(0xFF6200EE)
    private val secondaryColor = Color(0xFF03DAC6)
    private val correctColor = Color(0xFF4CAF50)
    private val incorrectColor = Color(0xFFF44336)
    private val surfaceColor = Color(0xFFFFFFFF)
    private val onPrimaryColor = Color(0xFFFFFFFF)
    private val timerColor = Color(0xFFFF5252)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                var categoriaSeleccionada by remember { mutableStateOf<String?>(null) }
                var preguntaActual by remember { mutableStateOf<Pregunta?>(null) }
                var preguntasRestantes by remember { mutableStateOf(listOf<Pregunta>()) }
                var respuestaSeleccionada by remember { mutableStateOf<String?>(null) }
                var mostrarResultado by remember { mutableStateOf(false) }
                var modoContrareloj by remember { mutableStateOf(false) }
                var tiempoRestante by remember { mutableStateOf(30) }
                var tiempoCorriendo by remember { mutableStateOf(false) }
                var puntuacion by remember { mutableStateOf(0) }
                var preguntaNumero by remember { mutableStateOf(1) }
                var juegoTerminado by remember { mutableStateOf(false) }
                val coroutineScope = rememberCoroutineScope()

                fun iniciarContrareloj() {
                    tiempoCorriendo = true
                    tiempoRestante = 30
                    coroutineScope.launch {
                        while (tiempoRestante > 0 && tiempoCorriendo) {
                            delay(1000)
                            tiempoRestante--
                        }
                        if (tiempoRestante == 0) {
                            mostrarResultado = true
                            tiempoCorriendo = false
                        }
                    }
                }

                fun seleccionarCategoria(categoria: String) {
                    categoriaSeleccionada = categoria
                    val preguntasCategoria = preguntas.filter { it.categoria == categoria }.shuffled()
                    preguntasRestantes = preguntasCategoria
                    preguntaActual = preguntasRestantes.firstOrNull()
                    respuestaSeleccionada = null
                    mostrarResultado = false
                    preguntaNumero = 1
                    juegoTerminado = false
                    if (!modoContrareloj) {
                        puntuacion = 0 // Reiniciar puntuación para modo normal
                    }
                    if (modoContrareloj) {
                        iniciarContrareloj()
                    }
                }

                fun seleccionarRespuesta(respuesta: String) {
                    respuestaSeleccionada = respuesta
                    mostrarResultado = true
                    tiempoCorriendo = false

                    if (respuesta == preguntaActual?.respuestaCorrecta) {
                        if (modoContrareloj) {
                            puntuacion += tiempoRestante
                        } else {
                            puntuacion += 10 // 10 puntos por respuesta correcta en modo normal
                        }
                    }
                }

                fun continuarJuego() {
                    if (modoContrareloj) {
                        // En modo contrareloj, generar nueva pregunta aleatoria de cualquier categoría
                        preguntaActual = preguntas.random()
                        respuestaSeleccionada = null
                        mostrarResultado = false
                        tiempoRestante = 30
                        iniciarContrareloj()
                    } else {
                        // En modo normal, pasar a la siguiente pregunta de la misma categoría
                        if (preguntaNumero < 5) {
                            preguntaNumero++
                            preguntaActual = preguntasRestantes.getOrNull(preguntaNumero - 1)
                            respuestaSeleccionada = null
                            mostrarResultado = false
                        } else {
                            // Completadas las 5 preguntas
                            juegoTerminado = true
                        }
                    }
                }

                fun reiniciarJuego() {
                    categoriaSeleccionada = null
                    preguntaActual = null
                    preguntasRestantes = emptyList()
                    respuestaSeleccionada = null
                    mostrarResultado = false
                    modoContrareloj = false
                    tiempoCorriendo = false
                    puntuacion = 0
                    preguntaNumero = 1
                    juegoTerminado = false
                }

                fun iniciarModoContrareloj() {
                    modoContrareloj = true
                    puntuacion = 0
                    // No seleccionar categoría automáticamente, mostrar opciones
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF5F5F5)
                ) {
                    if (categoriaSeleccionada == null) {
                        PantallaInicio(
                            onCategoriaSeleccionada = {
                                modoContrareloj = false
                                seleccionarCategoria(it)
                            },
                            onModoContrareloj = { iniciarModoContrareloj() },
                            modoContrareloj = modoContrareloj
                        )
                    } else if (preguntaActual != null && !mostrarResultado && !juegoTerminado) {
                        if (modoContrareloj) {
                            PantallaPreguntaContrareloj(
                                pregunta = preguntaActual!!,
                                tiempoRestante = tiempoRestante,
                                puntuacion = puntuacion,
                                onRespuestaSeleccionada = { seleccionarRespuesta(it) },
                                onVolver = { reiniciarJuego() }
                            )
                        } else {
                            PantallaPregunta(
                                pregunta = preguntaActual!!,
                                puntuacion = puntuacion,
                                preguntaNumero = preguntaNumero,
                                onRespuestaSeleccionada = { seleccionarRespuesta(it) }
                            )
                        }
                    } else if (mostrarResultado || juegoTerminado) {
                        val esCorrecta = respuestaSeleccionada == preguntaActual?.respuestaCorrecta
                        PantallaResultado(
                            esCorrecta = esCorrecta,
                            modoContrareloj = modoContrareloj,
                            puntuacion = puntuacion,
                            juegoTerminado = juegoTerminado,
                            preguntaNumero = preguntaNumero,
                            onContinuar = { continuarJuego() },
                            onVolver = { reiniciarJuego() }
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun PantallaInicio(
        onCategoriaSeleccionada: (String) -> Unit,
        onModoContrareloj: () -> Unit,
        modoContrareloj: Boolean
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "AdivinaPues",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = primaryColor,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            if (!modoContrareloj) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Modo Clásico
                    Text(
                        text = "Modo Clásico - 5 Preguntas",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = primaryColor,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Botones de categoría
                    listOf(
                        Triple("Cine", "🎬 Cine", Color(0xFFFF5722)),
                        Triple("Historia", "📜 Historia", Color(0xFF4CAF50)),
                        Triple("Fútbol", "⚽ Fútbol", Color(0xFF2196F3)),
                        Triple("Geografía", "🌎 Geografía", Color(0xFFFF9800))
                    ).forEach { (categoria, texto, color) ->
                        Button(
                            onClick = { onCategoriaSeleccionada(categoria) },
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(60.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = color,
                                contentColor = onPrimaryColor
                            ),
                            border = BorderStroke(2.dp, color.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = texto,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Separador
                    Spacer(modifier = Modifier.height(24.dp))

                    // Modo Contrareloj
                    Text(
                        text = "Modo Contrareloj",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = timerColor,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Button(
                        onClick = onModoContrareloj,
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(60.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = timerColor,
                            contentColor = onPrimaryColor
                        ),
                        border = BorderStroke(2.dp, Color(0xFFD32F2F))
                    ) {
                        Text(
                            text = "⏱️ Contrareloj (30s)",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // Selección de categoría para modo contrareloj
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Modo Contrareloj - Selecciona Categoría",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = timerColor,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Botones de categoría para contrareloj
                    listOf(
                        Triple("Cine", "🎬 Cine", Color(0xFFFF5722)),
                        Triple("Historia", "📜 Historia", Color(0xFF4CAF50)),
                        Triple("Fútbol", "⚽ Fútbol", Color(0xFF2196F3)),
                        Triple("Geografía", "🌎 Geografía", Color(0xFFFF9800))
                    ).forEach { (categoria, texto, color) ->
                        Button(
                            onClick = { onCategoriaSeleccionada(categoria) },
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(60.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = color,
                                contentColor = onPrimaryColor
                            ),
                            border = BorderStroke(2.dp, color.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = texto,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onModoContrareloj() }, // Volver atrás
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Gray,
                            contentColor = onPrimaryColor
                        )
                    ) {
                        Text(text = "Volver", fontSize = 16.sp)
                    }
                }
            }
        }
    }

    @Composable
    fun PantallaPregunta(
        pregunta: Pregunta,
        puntuacion: Int,
        preguntaNumero: Int,
        onRespuestaSeleccionada: (String) -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sistema de puntuación
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Card(
                    modifier = Modifier.padding(4.dp),
                    colors = CardDefaults.cardColors(containerColor = primaryColor),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Puntos: $puntuacion",
                        color = onPrimaryColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = "Pregunta $preguntaNumero/5",
                    style = MaterialTheme.typography.titleSmall,
                    color = primaryColor,
                    fontWeight = FontWeight.Medium
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = surfaceColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Categoría: ${pregunta.categoria}",
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryColor,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = pregunta.texto,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Black,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pregunta.opciones.forEach { opcion ->
                    OutlinedButton(
                        onClick = { onRespuestaSeleccionada(opcion) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = primaryColor
                        ),
                        border = BorderStroke(2.dp, primaryColor)
                    ) {
                        Text(
                            text = opcion,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun PantallaPreguntaContrareloj(
        pregunta: Pregunta,
        tiempoRestante: Int,
        puntuacion: Int,
        onRespuestaSeleccionada: (String) -> Unit,
        onVolver: () -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Puntuación en la esquina superior izquierda
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                Card(
                    modifier = Modifier.padding(4.dp),
                    colors = CardDefaults.cardColors(containerColor = timerColor),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Puntos: $puntuacion",
                        color = onPrimaryColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Contador de tiempo
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(40.dp))
                    .background(timerColor.copy(alpha = 0.2f))
                    .border(
                        BorderStroke(4.dp, timerColor),
                        RoundedCornerShape(40.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$tiempoRestante",
                    color = timerColor,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Pregunta
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = surfaceColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Modo Contrareloj: ${pregunta.categoria}",
                        style = MaterialTheme.typography.labelMedium,
                        color = timerColor,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = pregunta.texto,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Black,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Opciones de respuesta
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pregunta.opciones.forEach { opcion ->
                    OutlinedButton(
                        onClick = { onRespuestaSeleccionada(opcion) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = primaryColor
                        ),
                        border = BorderStroke(2.dp, primaryColor)
                    ) {
                        Text(
                            text = opcion,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Botón para salir
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onVolver,
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = timerColor,
                    contentColor = onPrimaryColor
                )
            ) {
                Text(text = "Salir", fontSize = 16.sp)
            }
        }
    }

    @Composable
    fun PantallaResultado(
        esCorrecta: Boolean,
        modoContrareloj: Boolean,
        puntuacion: Int,
        juegoTerminado: Boolean,
        preguntaNumero: Int,
        onContinuar: () -> Unit,
        onVolver: () -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Indicador circular
            Card(
                modifier = Modifier
                    .width(200.dp)
                    .height(200.dp),
                shape = RoundedCornerShape(100.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (juegoTerminado) primaryColor else if (esCorrecta) correctColor else incorrectColor
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (juegoTerminado) "🎉" else if (esCorrecta) "✓" else "✗",
                            color = surfaceColor,
                            fontSize = 72.sp
                        )
                        Text(
                            text = "$puntuacion",
                            color = surfaceColor,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Mensaje
            Text(
                text = when {
                    juegoTerminado -> "¡Juego Completado!"
                    esCorrecta -> "¡Correcto!"
                    else -> "Incorrecto"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (juegoTerminado) primaryColor else if (esCorrecta) correctColor else incorrectColor,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = when {
                    juegoTerminado -> "Puntuación final: $puntuacion puntos"
                    modoContrareloj && esCorrecta -> "Obtuviste puntos por velocidad"
                    modoContrareloj && !esCorrecta -> "Tiempo agotado"
                    esCorrecta -> "¡Sigue así! +10 puntos"
                    else -> "Puntuación actual: $puntuacion"
                },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 16.dp),
                textAlign = TextAlign.Center
            )

            // Botones
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!juegoTerminado && (modoContrareloj || preguntaNumero < 5)) {
                    Button(
                        onClick = onContinuar,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryColor,
                            contentColor = onPrimaryColor
                        )
                    ) {
                        Text(text = "Siguiente", fontSize = 16.sp)
                    }
                }

                Button(
                    onClick = onVolver,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (modoContrareloj) timerColor else primaryColor,
                        contentColor = onPrimaryColor
                    )
                ) {
                    Text(
                        text = if (juegoTerminado) "Menú Principal" else if (modoContrareloj) "Salir" else "Menú",
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}