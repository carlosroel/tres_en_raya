package com.example.tresenraya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tresenraya.ui.theme.TresEnRayaTheme

// Paleta de diferenciación visual para jugadores y casillas ganadoras
private val ColorJugadorX = Color(0xFF1E88E5) // Azul para X
private val ColorJugadorO = Color(0xFFE53935) // Rojo para O
private val ColorVictoria = Color(0xFF2E7D32) // Verde para resaltar la línea ganadora

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TresEnRayaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    JuegoTresEnRaya(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

/**
 * Pantalla principal del juego Tres en Raya.
 * Centraliza el estado (State Hoisting) y coordina el marcador, estado, tablero y reinicio.
 */

// este es el cerebro de la pantalla, aquí están las variables

@Composable
fun JuegoTresEnRaya(modifier: Modifier = Modifier) {
    // Estados principales de la ronda actual
    var tablero by remember { mutableStateOf(List(9) { "" }) }
    var turnoActual by remember { mutableStateOf("X") }
    var ganador by remember { mutableStateOf<String?>(null) }
    var lineaGanadora by remember { mutableStateOf<List<Int>?>(null) }
    var esEmpate by remember { mutableStateOf(false) }

    // Estados del marcador acumulativo (persisten al reiniciar la ronda)
    var victoriasX by remember { mutableIntStateOf(0) }
    var victoriasO by remember { mutableIntStateOf(0) }

    val partidaFinalizada = ganador != null || esEmpate

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Tic Tac Toe",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Reto adicional: Marcador acumulativo en la parte superior
        MarcadorAcumulativo(
            victoriasX = victoriasX,
            victoriasO = victoriasO
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Indicador de turno actual o resultado final
        IndicadorEstado(
            turnoActual = turnoActual,
            ganador = ganador,
            esEmpate = esEmpate
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Tablero interactivo de 3x3 casillas
        TableroTresEnRaya(
            tablero = tablero,
            lineaGanadora = lineaGanadora,
            partidaFinalizada = partidaFinalizada,
            alPresionarCasilla = { indice ->
                // No permitir sobrescribir casillas ni jugar cuando la partida terminó
                if (tablero[indice].isEmpty() && !partidaFinalizada) {
                    val nuevoTablero = tablero.toMutableList().also {
                        it[indice] = turnoActual
                    }
                    tablero = nuevoTablero

                    // Evaluar victoria o empate después de cada jugada válida
                    val combinacion = obtenerLineaGanadora(nuevoTablero)
                    if (combinacion != null) {
                        ganador = turnoActual
                        lineaGanadora = combinacion
                        if (turnoActual == "X") victoriasX++ else victoriasO++
                    } else if (nuevoTablero.all { it.isNotEmpty() }) {
                        esEmpate = true
                    } else {
                        turnoActual = if (turnoActual == "X") "O" else "X"
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Botón para limpiar el tablero y devolver el turno al jugador X
        Button(
            onClick = {
                tablero = List(9) { "" }
                turnoActual = "X"
                ganador = null
                lineaGanadora = null
                esEmpate = false
            },
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = "Reiniciar Juego",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Muestra las victorias acumuladas de X y O sin reiniciarse entre rondas.
 */
@Composable
fun MarcadorAcumulativo(
    victoriasX: Int,
    victoriasO: Int
) {
    Row(
        modifier = Modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TarjetaPuntaje(
            etiqueta = "Jugador X",
            puntaje = victoriasX,
            colorJugador = ColorJugadorX,
            modifier = Modifier.weight(1f)
        )
        TarjetaPuntaje(
            etiqueta = "Jugador O",
            puntaje = victoriasO,
            colorJugador = ColorJugadorO,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TarjetaPuntaje(
    etiqueta: String,
    puntaje: Int,
    colorJugador: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.5.dp, colorJugador.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = etiqueta,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorJugador
            )
            Text(
                text = puntaje.toString(),
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Muestra de quién es el turno actual o anuncia el resultado al finalizar la partida.
 */
@Composable
fun IndicadorEstado(
    turnoActual: String,
    ganador: String?,
    esEmpate: Boolean
) {
    val mensaje = when {
        ganador != null -> "¡Ganó el jugador $ganador!"
        esEmpate -> "¡Empate!"
        else -> "Turno de: $turnoActual"
    }

    val colorTexto = when {
        ganador == "X" -> ColorJugadorX
        ganador == "O" -> ColorJugadorO
        esEmpate -> MaterialTheme.colorScheme.onSurfaceVariant
        turnoActual == "X" -> ColorJugadorX
        else -> ColorJugadorO
    }

    Surface(
        modifier = Modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colorTexto.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, colorTexto.copy(alpha = 0.35f))
    ) {
        Text(
            text = mensaje,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colorTexto,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Construye la cuadrícula de 3 filas x 3 columnas utilizando Column y Row anidados.
 */
@Composable
fun TableroTresEnRaya(
    tablero: List<String>,
    lineaGanadora: List<Int>?,
    partidaFinalizada: Boolean,
    alPresionarCasilla: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        for (fila in 0..2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (columna in 0..2) {
                    val indice = fila * 3 + columna
                    val simbolo = tablero[indice]
                    val esCasillaGanadora = lineaGanadora?.contains(indice) == true

                    CasillaTablero(
                        simbolo = simbolo,
                        esCasillaGanadora = esCasillaGanadora,
                        habilitada = simbolo.isEmpty() && !partidaFinalizada,
                        onClick = { alPresionarCasilla(indice) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                }
            }
        }
    }
}

/**
 * Botón individual del tablero. Muestra X en azul u O en rojo, y resalta si pertenece a la victoria.
 */
@Composable
fun CasillaTablero(
    simbolo: String,
    esCasillaGanadora: Boolean,
    habilitada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorFondo = if (esCasillaGanadora) {
        ColorVictoria.copy(alpha = 0.20f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val colorBorde = if (esCasillaGanadora) {
        ColorVictoria
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    val colorSimbolo = if (simbolo == "X") ColorJugadorX else ColorJugadorO

    Button(
        onClick = onClick,
        enabled = habilitada, // esto es para desactivar el click en la casilla cuando ya es seleccionda
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(0.dp),
        border = BorderStroke(width = if (esCasillaGanadora) 2.5.dp else 1.dp, color = colorBorde),
        colors = ButtonDefaults.buttonColors(
            containerColor = colorFondo,
            disabledContainerColor = colorFondo
        )
    ) {
        Text(
            text = simbolo,
            fontSize = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colorSimbolo
        )
    }
}

/**
 * Evalúa las 8 combinaciones posibles de victoria (3 horizontales, 3 verticales y 2 diagonales).
 * Retorna los índices de las 3 casillas ganadoras, o null si aún no hay ganador.
 */
internal fun obtenerLineaGanadora(tablero: List<String>): List<Int>? {
    val combinacionesGanadoras = listOf(
        listOf(0, 1, 2), // Fila superior
        listOf(3, 4, 5), // Fila central
        listOf(6, 7, 8), // Fila inferior
        listOf(0, 3, 6), // Columna izquierda
        listOf(1, 4, 7), // Columna central
        listOf(2, 5, 8), // Columna derecha
        listOf(0, 4, 8), // Diagonal principal
        listOf(2, 4, 6)  // Diagonal inversa
    )

    for (linea in combinacionesGanadoras) {
        val (a, b, c) = linea
        if (tablero[a].isNotEmpty() && tablero[a] == tablero[b] && tablero[a] == tablero[c]) {
            return linea
        }
    }
    return null
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun JuegoTresEnRayaPreview() {
    TresEnRayaTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            JuegoTresEnRaya(modifier = Modifier.padding(innerPadding))
        }
    }
}
