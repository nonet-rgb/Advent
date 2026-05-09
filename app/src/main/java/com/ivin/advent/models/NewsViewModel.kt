package com.ivin.advent.models

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.runtime.mutableStateOf
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class NewsViewModel : ViewModel() {
    // This would eventually come from Firebase
    private val _unreadCount = MutableStateFlow(3)
    val unreadCount: StateFlow<Int> = _unreadCount

    fun markAllAsRead() {
        _unreadCount.value = 0
    }

    // Inside NewsViewModel
    private val db =
        FirebaseDatabase.getInstance().getReference("news")

    init {
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Count items that haven't been 'read' by the user
                // (Requires a 'readBy' list or timestamp logic in your DB)
                val count = snapshot.childrenCount.toInt()
                _unreadCount.value = count
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
