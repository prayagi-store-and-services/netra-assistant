package com.prayagi.netraassistant.assistant

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.prayagi.netraassistant.actions.DeviceActions
import com.prayagi.netraassistant.ai.AiResult
import com.prayagi.netraassistant.ai.AiSettings
import com.prayagi.netraassistant.ai.GeminiClient
import com.prayagi.netraassistant.ai.SecureStore
import com.prayagi.netraassistant.ai.Turn
import com.prayagi.netraassistant.memory.MemoryCommand
import com.prayagi.netraassistant.memory.MemoryStore

/**
 * One brain for the app screen and hands-free mode. Order: memory commands, then on-device
 * answers (battery, volume...), then Gemini for anything else. The callback runs on the main thread.
 */
class Reasoner(context: Context) {
    private val app = context.applicationContext
    private val secure = SecureStore(app)
    val memory = MemoryStore(secure)
    val settings = AiSettings(secure)
    private val device = DeviceActions(app)
    private val history = mutableListOf<Turn>()
    private val main = Handler(Looper.getMainLooper())

    fun answer(q: String, done: (String) -> Unit) {
        try { answerUnsafe(q, done) } catch (e: Exception) { done("Is jawab mein gadbad hui, dobara boliye.") }
    }

    private fun answerUnsafe(q: String, done: (String) -> Unit) {
        when (val mc = MemoryCommand.parse(q)) {
            is MemoryCommand.Remember -> {
                done(if (memory.add(mc.fact)) "Theek hai, yaad rakh liya: ${mc.fact}" else "Yeh yaad nahi rakh paayi.")
                return
            }
            MemoryCommand.Recall -> {
                val f = memory.facts()
                done(if (f.isEmpty()) "Abhi aapne mujhe kuch yaad rakhne ko nahi kaha." else "Mujhe yeh yaad hai: " + f.joinToString("; "))
                return
            }
            MemoryCommand.Forget -> {
                memory.clear()
                done("Maine yaad ki hui saari baatein hata di hain.")
                return
            }
            null -> {}
        }
        val intents = IntentParser.parseAll(q)
        val local = !(intents.size == 1 && intents[0] == Intent.Unknown)
        if (local) {
            done(Responder.respondAll(Persona.NETRA_ONE, intents, device))
            return
        }
        val key = settings.key()
        if (key == null) {
            done("Iska jawab dene ke liye mujhe Gemini key chahiye. Brain tab mein key daaliye. Tab tak main battery, volume aur commands sambhal sakti hoon.")
            return
        }
        val request = Brain.request(memory.facts(), history.toList(), q)
        val model = settings.model()
        Thread {
            val res = GeminiClient.generate(key, model, request)
            main.post {
                val line = when (res) {
                    is AiResult.Text -> {
                        history.add(Turn(true, q)); history.add(Turn(false, res.text))
                        while (history.size > 12) history.removeAt(0)
                        res.text
                    }
                    is AiResult.Failed -> "Abhi jawab nahi la paayi: ${res.reason}."
                }
                done(line)
            }
        }.start()
    }
}
