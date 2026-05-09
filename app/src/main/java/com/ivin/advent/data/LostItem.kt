package com.ivin.advent.data

data class LostItem(
    val id: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val contact: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
