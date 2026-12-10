package com.prayagi.netraassistant.voice

import android.content.Context

/**
 * Whether hands-free listening should be on. Default ON: once mic permission is granted,
 * Netra One listens for the wake name by itself. The user's switch choice is remembered.
 * Also remembers the online-voice opt-in (audio goes to the phone's online speech service)
 * and whether the one-time opt-in dialog was already shown.
 */
class HandsFreePrefs(ctx: Context) {
    private val prefs = ctx.applicationContext.getSharedPreferences("netraone", Context.MODE_PRIVATE)

    fun enabled(): Boolean = prefs.getBoolean(KEY, true)

    fun setEnabled(on: Boolean) {
        prefs.edit().putBoolean(KEY, on).apply()
    }

    fun onlineVoice(): Boolean = prefs.getBoolean(ONLINE, false)

    fun setOnlineVoice(on: Boolean) {
        prefs.edit().putBoolean(ONLINE, on).apply()
    }

    fun optInAsked(): Boolean = prefs.getBoolean(ASKED, false)

    fun setOptInAsked(asked: Boolean) {
        prefs.edit().putBoolean(ASKED, asked).apply()
    }

    companion object {
        private const val KEY = "handsfree_enabled"
        private const val ONLINE = "online_voice_allowed"
        private const val ASKED = "online_voice_asked"
    }
}
