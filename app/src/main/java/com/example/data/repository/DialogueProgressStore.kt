package com.example.data.repository

import android.content.Context

class DialogueProgressStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getCompletedIds(): Set<String> {
        return prefs.getStringSet(KEY_COMPLETED_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun markCompleted(dialogueId: String): Set<String> {
        val updated = getCompletedIds() + dialogueId
        prefs.edit().putStringSet(KEY_COMPLETED_IDS, updated).apply()
        return updated
    }

    fun clearAll() {
        prefs.edit().remove(KEY_COMPLETED_IDS).apply()
    }

    companion object {
        private const val PREFS_NAME = "dialogue_progress_prefs"
        private const val KEY_COMPLETED_IDS = "completed_dialogue_ids"
    }
}
