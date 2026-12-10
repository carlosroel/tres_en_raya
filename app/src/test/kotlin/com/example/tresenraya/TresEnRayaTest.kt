package com.example.tresenraya

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TresEnRayaTest {

    @Test
    fun tableroVacio_noTieneGanador() {
        val tablero = List(9) { "" }
        assertNull(obtenerLineaGanadora(tablero))
    }

    @Test
    fun lineaHorizontal_detectaVictoria() {
        val tablero = listOf(
            "X", "X", "X",
            "O", "O", "",
            "", "", ""
        )
        assertEquals(listOf(0, 1, 2), obtenerLineaGanadora(tablero))
    }

    @Test
    fun lineaVertical_detectaVictoria() {
        val tablero = listOf(
            "O", "X", "",
            "O", "X", "",
            "O", "", "X"
        )
        assertEquals(listOf(0, 3, 6), obtenerLineaGanadora(tablero))
    }

    @Test
    fun lineaDiagonal_detectaVictoria() {
        val tablero = listOf(
            "X", "O", "",
            "O", "X", "",
            "", "", "X"
        )
        assertEquals(listOf(0, 4, 8), obtenerLineaGanadora(tablero))
    }

    @Test
    fun tableroEnEmpate_retornaNull() {
        val tablero = listOf(
            "X", "O", "X",
            "X", "O", "O",
            "O", "X", "X"
        )
        assertNull(obtenerLineaGanadora(tablero))
    }
}
