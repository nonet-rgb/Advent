package com.ivin.advent.data

data class ChurchNews (
    val title: String = "",
    val content: String = "",
    val category: String = "General",
    val timestamp: com.google.firebase.Timestamp? = com.google.firebase.Timestamp.now()
)
