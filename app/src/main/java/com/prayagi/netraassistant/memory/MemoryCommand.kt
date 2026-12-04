package com.prayagi.netraassistant.memory

/** Spoken memory commands, handled on the phone (no AI call). */
sealed class MemoryCommand {
    data class Remember(val fact: String) : MemoryCommand()
    object Recall : MemoryCommand()
    object Forget : MemoryCommand()

    companion object {
        private val rememberLead = listOf("yaad rakho", "yaad rakhna", "yaad rakhiye", "remember that", "remember", "याद रखो", "याद रखना", "याद रखिए")
        private val recall = listOf("kya yaad hai", "kya yaad rakha", "what do you remember", "meri yaad", "क्या याद है")
        private val forget = listOf("sab bhool jao", "sab bhul jao", "yaad mita do", "forget everything", "सब भूल जाओ")

        fun parse(input: String): MemoryCommand? {
            val t = input.trim().trimEnd('.', '!', '?', '।').trim()
            val low = t.lowercase()
            if (forget.any { low.contains(it) }) return Forget
            if (recall.any { low.contains(it) }) return Recall
            for (lead in rememberLead) {
                val idx = low.indexOf(lead)
                if (idx in 0..12) {
                    val rest = t.substring(idx + lead.length).trim().trimStart(':', ',', '-').trim()
                    val cleaned = rest.removePrefix("ki ").removePrefix("कि ").trim()
                    if (cleaned.isNotEmpty()) return Remember(cleaned)
                }
            }
            return null
        }
    }
}
