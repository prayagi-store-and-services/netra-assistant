package com.prayagi.netraassistant.assistant

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class GeminiClient(context: Context) {
    private val prefs = context.getSharedPreferences("netra_brain_prefs", Context.MODE_PRIVATE)

    fun getKey(): String = prefs.getString("gemini_key", "") ?: ""
    fun setKey(key: String) { prefs.edit().putString("gemini_key", key.trim()).apply() }

    suspend fun askGemini(prompt: String, memoryFacts: List<String>): String = withContext(Dispatchers.IO) {
        val apiKey = getKey()
        if (apiKey.isBlank()) {
            return@withContext "Gemini API key is missing. Please set your Gemini API key in the Brain tab."
        }

        val maskedPrompt = PiiMasker.mask(prompt)
        val contextInfo = if (memoryFacts.isNotEmpty()) {
            "Remembered facts:\n" + memoryFacts.joinToString("\n") { "- $it" } + "\n\n"
        } else ""

        val fullText = "${contextInfo}User question: $maskedPrompt\nAnswer helpfully and concisely in the same language as the question, following the persona of Netra One (warm, direct, Hindi female assistant)."

        try {
            val urlStr = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=$apiKey"
            val url = URL(urlStr)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
                connectTimeout = 10000
                readTimeout = 10000
            }

            val jsonBody = JSONObject().apply {
                val contentsArr = JSONArray()
                val contentObj = JSONObject()
                val partsArr = JSONArray()
                val partObj = JSONObject().put("text", fullText)
                partsArr.put(partObj)
                contentObj.put("parts", partsArr)
                contentsArr.put(contentObj)
                put("contents", contentsArr)
            }

            conn.outputStream.use { os ->
                val input = jsonBody.toString().toByteArray(Charsets.UTF_8)
                os.write(input, 0, input.size)
            }

            val responseCode = conn.responseCode
            if (responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8))
                val responseStr = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    responseStr.append(line)
                }
                reader.close()

                val root = JSONObject(responseStr.toString())
                val candidates = root.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text", "No response text.")
                    }
                }
                return@withContext "Gemini response error: empty candidates."
            } else {
                val reader = BufferedReader(InputStreamReader(conn.errorStream ?: conn.inputStream, Charsets.UTF_8))
                val errStr = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    errStr.append(line)
                }
                reader.close()
                return@withContext "Gemini API error ($responseCode): $errStr"
            }
        } catch (e: Exception) {
            return@withContext "Gemini connection error: ${e.localizedMessage ?: e.toString()}"
        }
    }
}
