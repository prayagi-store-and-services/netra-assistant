package com.prayagi.netraassistant.voice

import android.content.Context
import android.os.Build
import android.speech.SpeechRecognizer
import com.prayagi.netraassistant.BuildConfigInfo
import com.prayagi.netraassistant.CrashLog
import com.prayagi.netraassistant.commands.ActionLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Plain-text snapshot of why voice can or cannot start, so the owner can paste it in a message
 * instead of sending a screenshot. Read-only: it never starts the mic and stores nothing.
 */
object VoiceDiagnostics {
    fun text(ctx: Context): String {
        val app = ctx.applicationContext
        val prefs = HandsFreePrefs(app)
        val offline = Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(app)
        val any = SpeechRecognizer.isRecognitionAvailable(app)
        val stamp = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.getDefault()).format(Date())
        val b = StringBuilder()
        b.appendLine("Netra One voice diagnostics")
        b.appendLine("Time: $stamp")
        b.appendLine("App: v${BuildConfigInfo.VERSION}")
        b.appendLine("Phone: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
        b.appendLine("Offline recognition on this phone: ${if (offline) "yes" else "no"}")
        b.appendLine("Any speech recognizer installed: ${if (any) "yes" else "no"}")
        b.appendLine("Online voice allowed by user: ${if (prefs.onlineVoice()) "yes" else "no"}")
        b.appendLine("Hands-free wanted: ${if (prefs.enabled()) "yes" else "no"}")
        b.appendLine("Hands-free running: ${if (HandsFree.running) "yes" else "no"}")
        b.appendLine("Ring state: ${HandsFree.state.name}")
        b.appendLine("Last status: ${HandsFree.lastStatus}")
        if (HandsFree.transcript.isNotBlank()) b.appendLine("Last heard: ${HandsFree.transcript}")
        val crash = CrashLog.read(app)
        if (crash.isNullOrBlank()) {
            b.appendLine("Crash log: none")
        } else {
            b.appendLine("Crash log (first lines):")
            crash.lineSequence().take(6).forEach { b.appendLine("  $it") }
        }
        b.appendLine("Last actions:")
        if (ActionLog.entries.isEmpty()) {
            b.appendLine("  (none)")
        } else {
            ActionLog.entries.take(10).forEach { b.appendLine("  ${it.time} ${it.line}") }
        }
        return b.toString().trimEnd()
    }
}
