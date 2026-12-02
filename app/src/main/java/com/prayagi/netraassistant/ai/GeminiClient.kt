package com.prayagi.netraassistant.ai

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class Turn(val fromUser: Boolean, val text: String)

sealed class AiResult {
    data class Text(val text: String) : AiResult()
    data class Failed(val reason: String) : AiResult()
}

/** Gemini API (free tier) over HTTPS. Only masked text is ever passed in. */
object GeminiClient {
    const val DEFAULT_MODEL = "gemini-3.5-flash-lite"

    fun buildRequest(systemPrompt: String, history: List<Turn>, userText: String): String {
        val contents = JSONArray()
        for (t in history) {
            contents.put(
                JSONObject()
                    .put("role", if (t.fromUser) "user" else "model")
                    .put("parts", JSONArray().put(JSONObject().put("text", t.text)))
            )
        }
        contents.put(
            JSONObject().put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", userText)))
        )
        return JSONObject()
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
            .put("contents", contents)
            .toString()
    }

    fun parseResponse(code: Int, body: String): AiResult {
        if (code == 429) return AiResult.Failed("free limit poori ho gayi (rate limit), thodi der baad try kijiye")
        if (code == 400 || code == 401 || code == 403) return AiResult.Failed("API key sahi nahi hai ya kaam nahi kar rahi (code $code)")
        if (code !in 200..299) return AiResult.Failed("server error (code $code)")
        return try {
            val parts = JSONObject(body).getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
            val sb = StringBuilder()
            for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text", ""))
            val out = sb.toString().trim()
            if (out.isEmpty()) AiResult.Failed("jawab khaali aaya") else AiResult.Text(out)
        } catch (e: Exception) {
            AiResult.Failed("jawab samajh nahi aaya")
        }
    }

    /** Blocking. Call off the main thread. */
    fun generate(apiKey: String, model: String, requestBody: String): AiResult = try {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
        val c = url.openConnection() as HttpURLConnection
        c.requestMethod = "POST"
        c.connectTimeout = 15000
        c.readTimeout = 30000
        c.doOutput = true
        c.setRequestProperty("Content-Type", "application/json")
        c.setRequestProperty("x-goog-api-key", apiKey)
        c.outputStream.use { it.write(requestBody.toByteArray(Charsets.UTF_8)) }
        val code = c.responseCode
        val stream = if (code in 200..299) c.inputStream else c.errorStream
        val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
        c.disconnect()
        parseResponse(code, body)
    } catch (e: java.io.IOException) {
        AiResult.Failed("internet nahi mila")
    } catch (e: Exception) {
        AiResult.Failed("kuch gadbad hui")
    }
}
