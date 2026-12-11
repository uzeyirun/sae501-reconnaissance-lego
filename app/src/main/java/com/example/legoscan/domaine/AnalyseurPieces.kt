package com.example.legoscan.domaine

class AnalyseurPieces(
    private val classifieur: Classifieur,
    private val labels: List<String>
) {
    init {
        require(labels.isNotEmpty()) { "La liste des labels est vide" }
    }

    fun analyser(entree: FloatArray): Prediction {
        val scores = classifieur.scores(entree)
        require(scores.size == labels.size) {
            "Le modèle renvoie ${scores.size} scores pour ${labels.size} labels"
        }
        val indice = scores.indices.maxBy { scores[it] }
        return Prediction(labels[indice], scores[indice])
    }
}