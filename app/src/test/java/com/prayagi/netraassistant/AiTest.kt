package com.prayagi.netraassistant

import com.prayagi.netraassistant.ai.AiResult
import com.prayagi.netraassistant.ai.GeminiClient
import com.prayagi.netraassistant.ai.PiiMasker
import com.prayagi.netraassistant.ai.Turn
import com.prayagi.netraassistant.assistant.Brain
import com.prayagi.netraassistant.memory.MemoryCommand
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiTest {
    @Test fun masksPersonalNumbers() {
        val t = PiiMasker.mask("call 9876543210, aadhaar 1234 5678 9012, pan ABCDE1234F, a@b.com, acct 123456789012")
        assertFalse(t.contains("9876543210"))
        assertFalse(t.contains("5678"))
        assertFalse(t.contains("ABCDE1234F"))
        assertFalse(t.contains("a@b.com"))
        assertFalse(t.contains("123456789012"))
        assertTrue(t.contains("[PHONE]") && t.contains("[AADHAAR]") && t.contains("[PAN]") && t.contains("[EMAIL]"))
    }

    @Test fun plainTextUntouched() {
        assertEquals("aaj mausam kaisa hai 5 baje", PiiMasker.mask("aaj mausam kaisa hai 5 baje"))
    }

    @Test fun requestIsMaskedAndHasPersona() {
        val body = Brain.request(listOf("meri maa ka number 9876543210"), listOf(Turn(true, "hi"), Turn(false, "namaste")), "mera aadhaar 1234 5678 9012 hai")
        assertFalse(body.contains("9876543210"))
        assertFalse(body.contains("1234 5678 9012"))
        val j = JSONObject(body)
        assertEquals(3, j.getJSONArray("contents").length())
        assertEquals("model", j.getJSONArray("contents").getJSONObject(1).getString("role"))
        assertTrue(j.getJSONObject("systemInstruction").toString().contains("Netra One"))
    }

    @Test fun parsesGeminiResponse() {
        val ok = """{"candidates":[{"content":{"parts":[{"text":"Namaste"},{"text":" ji"}]}}]}"""
        assertEquals(AiResult.Text("Namaste ji"), GeminiClient.parseResponse(200, ok))
    }

    @Test fun failuresAreHonest() {
        assertTrue(GeminiClient.parseResponse(429, "") is AiResult.Failed)
        assertTrue(GeminiClient.parseResponse(403, "") is AiResult.Failed)
        assertTrue(GeminiClient.parseResponse(200, "{}") is AiResult.Failed)
        assertTrue(GeminiClient.parseResponse(500, "x") is AiResult.Failed)
    }

    @Test fun memoryCommands() {
        assertEquals(MemoryCommand.Remember("mere bete ka naam Aarav hai"), MemoryCommand.parse("yaad rakho ki mere bete ka naam Aarav hai"))
        assertEquals(MemoryCommand.Recall, MemoryCommand.parse("tumhe kya yaad hai"))
        assertEquals(MemoryCommand.Forget, MemoryCommand.parse("sab bhool jao"))
        assertEquals(null, MemoryCommand.parse("battery kitni hai"))
        assertEquals(null, MemoryCommand.parse("yaad rakho"))
    }
}
