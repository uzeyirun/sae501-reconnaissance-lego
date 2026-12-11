package com.example.legoscan.domaine

import org.junit.Assert.assertEquals
import org.junit.Test

class ClassifieurFactice(private val scoresFixes: FloatArray) : Classifieur {
    override fun scores(entree: FloatArray): FloatArray = scoresFixes
}

class AnalyseurPiecesTest {

    private val labels = listOf("brique_2x2", "brique_2x4", "plaque_1x6")

    @Test
    fun `renvoie la piece ayant le score le plus eleve`() {
        val analyseur = AnalyseurPieces(ClassifieurFactice(floatArrayOf(0.1f, 0.7f, 0.2f)), labels)

        val prediction = analyseur.analyser(FloatArray(0))

        assertEquals("brique_2x4", prediction.piece)
        assertEquals(0.7f, prediction.confiance, 0.0001f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `refuse un nombre de scores different du nombre de labels`() {
        val analyseur = AnalyseurPieces(ClassifieurFactice(floatArrayOf(0.5f, 0.5f)), labels)

        analyseur.analyser(FloatArray(0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `refuse une liste de labels vide`() {
        AnalyseurPieces(ClassifieurFactice(floatArrayOf()), emptyList())
    }
}