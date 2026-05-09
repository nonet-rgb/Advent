package com.ivin.advent.models

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ivin.advent.data.LostItem

class LostFoundViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    val lostItems = mutableStateListOf<LostItem>()

    init {
        fetchItems()
    }

    fun initCloudinary(context: Context) {
        val config = mapOf(
            "cloud_name" to "dg9mocwe1",
            "secure" to true
        )
        try {
            MediaManager.init(context, config)
        } catch (e: Exception) {
            // Already initialized or other error
        }
    }

    fun uploadItem(context: Context, imageUri: Uri, description: String, contact: String, onComplete: () -> Unit) {
        MediaManager.get().upload(imageUri)
            .unsigned("advent_preset") // Ensure you have created an unsigned preset named 'advent_preset' in Cloudinary Settings
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {}
                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                    val imageUrl = resultData?.get("secure_url") as? String ?: ""
                    saveToFirestore(imageUrl, description, contact, onComplete)
                }
                override fun onError(requestId: String?, error: ErrorInfo?) {
                    Toast.makeText(context, "Upload failed: ${error?.description}", Toast.LENGTH_LONG).show()
                }
                override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
            }).dispatch()
    }

    private fun saveToFirestore(imageUrl: String, description: String, contact: String, onComplete: () -> Unit) {
        val id = System.currentTimeMillis().toString()
        val item = LostItem(id, imageUrl, description, contact)
        db.collection("lost_items").document(id).set(item)
            .addOnSuccessListener {
                fetchItems()
                onComplete()
            }
    }

    fun fetchItems() {
        db.collection("lost_items")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    lostItems.clear()
                    val items = snapshot.toObjects(LostItem::class.java)
                    lostItems.addAll(items)
                }
            }
    }
}
