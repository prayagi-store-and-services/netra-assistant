package com.prayagi.netraassistant.assistant

import com.prayagi.netraassistant.ai.GeminiClient
import com.prayagi.netraassistant.ai.PiiMasker
import com.prayagi.netraassistant.ai.Turn

/** Builds the masked request for the AI. Pure, so it is unit tested. */
object Brain {
    const val MAX_HISTORY = 6

    fun request(facts: List<String>, history: List<Turn>, userText: String): String {
        val maskedFacts = facts.map { PiiMasker.mask(it) }
        val maskedHistory = history.takeLast(MAX_HISTORY).map { Turn(it.fromUser, PiiMasker.mask(it.text)) }
        return GeminiClient.buildRequest(NetraPrompt.system(maskedFacts), maskedHistory, PiiMasker.mask(userText))
    }
}
