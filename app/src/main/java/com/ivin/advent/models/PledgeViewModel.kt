package com.ivin.advent.models

import androidx.lifecycle.ViewModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.ivin.advent.data.Pledge


class PledgeViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val realtimeDb = FirebaseDatabase.getInstance()

    private val _pledges = MutableStateFlow<List<Pledge>>(emptyList())
    val pledges: StateFlow<List<Pledge>> = _pledges

    init {
        fetchMyPledges()
    }

    private fun fetchMyPledges() {
        val user = auth.currentUser ?: return

        db.collection("pledges")
            .whereEqualTo("userId", user.uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                val items = snapshot?.toObjects(Pledge::class.java) ?: emptyList()
                _pledges.value = items
            }
    }

    fun makePledge(amount: String, purpose: String) {
        val user = auth.currentUser ?: return
        val uid = user.uid

        // Fetch the user's full name from Realtime Database to match AuthViewModel saving logic
        realtimeDb.getReference("Users/$uid/fullName").get()
            .addOnSuccessListener { snapshot ->
                val fullName = snapshot.getValue(String::class.java) ?: "Unknown Member"

                val docRef = db.collection("pledges").document()
                val newPledge = Pledge(
                    id = docRef.id,
                    userId = uid,
                    fullName = fullName,
                    amount = amount,
                    purpose = purpose,
                    timestamp = Timestamp.now(),
                    isPaid = false
                )
                docRef.set(newPledge)
            }
    }
}