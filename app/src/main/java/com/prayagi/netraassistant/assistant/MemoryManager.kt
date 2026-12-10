package com.prayagi.netraassistant.assistant

import android.content.Context
import org.json.JSONArray

class MemoryManager(context: Context) {
    private val store = SecurePrefs(context, "netra_memory_prefs")

    fun getFacts(): List<String> {
        val jsonStr = store.get("facts_list") ?: "[]"
        val list = mutableListOf<String>()
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
        } catch (_: Exception) {}
        return list
    }

    fun addFact(fact: String) {
        val list = getFacts().toMutableList()
        val cleaned = fact.trim()
        if (cleaned.isNotEmpty() && !list.contains(cleaned)) {
            list.add(cleaned)
            if (list.size > 50) {
                list.removeAt(0)
            }
            saveList(list)
        }
    }

    fun removeFact(index: Int) {
        val list = getFacts().toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            saveList(list)
        }
    }

    fun clearFacts() {
        store.remove("facts_list")
    }

    private fun saveList(list: List<String>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        store.put("facts_list", arr.toString())
    }
}
