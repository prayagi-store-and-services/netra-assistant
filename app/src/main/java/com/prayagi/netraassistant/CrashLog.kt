package com.prayagi.netraassistant

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Local crash log. Written on the phone only, shown in the Log tab, never sent anywhere. */
object CrashLog {
    private fun file(ctx: Context) = File(ctx.applicationContext.filesDir, "crash.txt")

    fun install(ctx: Context) {
        val app = ctx.applicationContext
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            try {
                val stamp = SimpleDateFormat("dd MMM HH:mm:ss", Locale.getDefault()).format(Date())
                file(app).writeText("$stamp v${BuildConfigInfo.VERSION}\n" + e.stackTraceToString().take(3000))
            } catch (_: Throwable) {}
            prev?.uncaughtException(t, e)
        }
    }

    fun read(ctx: Context): String? = try {
        file(ctx).takeIf { it.exists() }?.readText()
    } catch (_: Exception) { null }

    fun clear(ctx: Context) { try { file(ctx).delete() } catch (_: Exception) {} }
}
