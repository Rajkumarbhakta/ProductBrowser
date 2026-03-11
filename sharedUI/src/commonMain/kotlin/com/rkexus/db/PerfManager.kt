package com.rkexus.db

import com.russhwolf.settings.Settings
import io.ktor.util.decodeBase64String
import io.ktor.util.encodeBase64

class PerfManager(private val setting: Settings) {

    companion object {
        const val SEARCH_HISTORY = "search_history"
    }

    fun setSearchHistory(searchHistory: List<String>) {
        setting.putString(
            SEARCH_HISTORY,
            searchHistory.joinToString(",")
        )
    }
    fun getSearchHistory(): List<String> {
        val history = setting.getStringOrNull(SEARCH_HISTORY)
        return history?.split(",") ?: emptyList()
    }


    fun clearSearchHistory(){
        setting.remove(SEARCH_HISTORY)
    }

    fun clearAll() {
        setting.clear()
    }

}