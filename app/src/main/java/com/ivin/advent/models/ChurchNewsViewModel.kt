package com.ivin.advent.models

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ivin.advent.data.ChurchNews
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ChurchNewsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FirebaseFirestore.getInstance()
    private val prefs = application.getSharedPreferences("church_news_prefs", Context.MODE_PRIVATE)

    private val _newsList = MutableStateFlow<List<ChurchNews>>(emptyList())
    val newsList: StateFlow<List<ChurchNews>> = _newsList.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    // Listener to update unread count if preferences change (e.g., from another screen or instance)
    private val preferenceListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == "last_read_timestamp") {
            calculateUnreadCount(_newsList.value)
        }
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(preferenceListener)
        fetchNews()
    }

    private fun fetchNews() {
        db.collection("news")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                val news = snapshot?.toObjects(ChurchNews::class.java) ?: emptyList()
                _newsList.value = news
                calculateUnreadCount(news)
            }
    }

    private fun calculateUnreadCount(news: List<ChurchNews>) {
        val lastReadTimestamp = prefs.getLong("last_read_timestamp", 0L)
        val count = news.count { 
            val timestamp = it.timestamp?.toDate()?.time ?: 0L
            timestamp > lastReadTimestamp
        }
        _unreadCount.value = count
    }

    fun markAllAsRead() {
        val latestTimestamp = _newsList.value.firstOrNull()?.timestamp?.toDate()?.time ?: 0L
        if (latestTimestamp > 0) {
            val lastRead = prefs.getLong("last_read_timestamp", 0L)
            if (latestTimestamp > lastRead) {
                prefs.edit().putLong("last_read_timestamp", latestTimestamp).apply()
                // The preferenceListener will trigger calculateUnreadCount
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        prefs.unregisterOnSharedPreferenceChangeListener(preferenceListener)
    }
}
