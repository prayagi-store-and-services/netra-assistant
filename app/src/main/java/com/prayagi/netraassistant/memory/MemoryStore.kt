package com.prayagi.netraassistant.memory

import com.prayagi.netraassistant.ai.SecureStore

/** Facts the user asked Netra One to remember. Encrypted on the phone. Capped so prompts stay small. */
class MemoryStore(private val store: SecureStore) {
    fun facts(): List<String> =
        store.get(KEY)?.split(SEP)?.filter { it.isNotBlank() } ?: emptyList()

    fun add(fact: String): Boolean {
        val f = fact.trim().replace(SEP, " ")
        if (f.isEmpty()) return false
        val list = (facts() + f.take(MAX_FACT)).takeLast(MAX_FACTS)
        return try { store.put(KEY, list.joinToString(SEP)); true } catch (e: Exception) { false }
    }

    fun clear() = store.remove(KEY)

    companion object {
        private const val KEY = "memory_facts"
        private const val SEP = "\u001F"
        const val MAX_FACTS = 50
        const val MAX_FACT = 300
    }
}
