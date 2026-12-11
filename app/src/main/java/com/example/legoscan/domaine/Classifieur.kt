package com.example.legoscan.domaine

interface Classifieur {
    fun scores(entree: FloatArray): FloatArray
}