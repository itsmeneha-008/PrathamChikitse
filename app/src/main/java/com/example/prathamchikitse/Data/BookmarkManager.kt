package com.example.prathamchikitse.data

import android.content.Context
import android.content.SharedPreferences

class BookmarkManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("bookmarks", Context.MODE_PRIVATE)

    fun toggleBookmark(id: String) {
        val current = isBookmarked(id)
        prefs.edit().putBoolean(id, !current).apply()
    }

    fun isBookmarked(id: String): Boolean {
        return prefs.getBoolean(id, false)
    }

    fun getBookmarkedIds(): List<String> {
        return prefs.all.filter { it.value as Boolean }.keys.toList()
    }
}
