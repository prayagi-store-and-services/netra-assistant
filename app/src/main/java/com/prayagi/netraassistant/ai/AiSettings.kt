package com.prayagi.netraassistant.ai

/** Gemini API key and model, kept encrypted on the phone. Entered by the owner in the Brain tab. */
class AiSettings(private val store: SecureStore) {
    fun key(): String? = store.get("gemini_key")?.takeIf { it.isNotBlank() }
    fun setKey(k: String): Boolean = try {
        if (k.isBlank()) store.remove("gemini_key") else store.put("gemini_key", k.trim())
        true
    } catch (e: Exception) { false }
    fun model(): String = store.get("gemini_model")?.takeIf { it.isNotBlank() } ?: GeminiClient.DEFAULT_MODEL
}
