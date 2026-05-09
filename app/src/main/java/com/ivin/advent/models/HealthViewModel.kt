package com.ivin.advent.models

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HealthViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    
    // Initializing with 8 as per the current HealthLaws list
    var progressStates = mutableStateOf<List<Boolean>>(List(8) { false })
        private set

    val completedCount by derivedStateOf {
        progressStates.value.count { it }
    }

    val progressPercent by derivedStateOf {
        if (progressStates.value.isNotEmpty()) completedCount.toFloat() / progressStates.value.size else 0f
    }

    init {
        fetchProgress()
    }

    private fun fetchProgress() {
        val userId = auth.currentUser?.uid ?: return
        val progressRef = database.getReference("Users/$userId/healthProgress")

        progressRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // We update the list based on the number of items we expect (8)
                val newList = List(8) { i ->
                    snapshot.child(i.toString()).getValue(Boolean::class.java) ?: false
                }
                progressStates.value = newList
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun updateProgress(index: Int, isChecked: Boolean) {
        val userId = auth.currentUser?.uid ?: return
        val progressRef = database.getReference("Users/$userId/healthProgress/$index")
        progressRef.setValue(isChecked)
    }
}
