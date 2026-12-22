package com.example.data

import com.example.data.model.MiniDialogue

object InitialDialogues {
    private val dialoguesCache: List<MiniDialogue> by lazy {
        InitialDialoguesEn.getDialogues() + InitialDialoguesDe.getDialogues()
    }

    fun getAllDialogues(): List<MiniDialogue> = dialoguesCache

    fun getDialogues(languageCode: String, levelCode: String): List<MiniDialogue> {
        return dialoguesCache.filter {
            it.language.equals(languageCode, ignoreCase = true) &&
                it.level.equals(levelCode, ignoreCase = true)
        }
    }

    fun findById(id: String): MiniDialogue? = dialoguesCache.firstOrNull { it.id == id }
}
