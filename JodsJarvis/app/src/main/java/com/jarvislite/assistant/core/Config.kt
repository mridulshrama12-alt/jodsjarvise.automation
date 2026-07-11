package com.jarvislite.assistant.core

/**
 * Only used for the "write <language> code for ..." feature.
 * Everything else in the app (calls, texts, apps, alarms, flashlight, wifi)
 * stays fully offline and never touches this.
 *
 * Get a genuinely free key (no card required for the free tier) at:
 * https://aistudio.google.com/apikey
 *
 * There is no such thing as a universal key that works for every user with
 * zero signup — paste your own personal free key below.
 */
object Config {
    const val GEMINI_API_KEY = "PUT_YOUR_FREE_GEMINI_KEY_HERE"
    const val GEMINI_MODEL = "gemini-2.0-flash"
}
