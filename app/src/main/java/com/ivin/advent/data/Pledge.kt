package com.ivin.advent.data

import com.google.firebase.Timestamp

data class Pledge(
    val id: String = "",
    val userId: String = "",       // Used for app filtering (privacy)
    val fullName: String = "",     // Used for your identification (Admin)
    val amount: String = "",
    val purpose: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val isPaid: Boolean = false
)
