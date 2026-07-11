package com.jarvislite.assistant.core

/**
 * Fully offline command parser. No network calls, no API key needed.
 * Uses simple pattern/keyword matching on the spoken text to figure out
 * what the user wants, then hands off to ActionExecutor.
 *
 * This is less flexible than an LLM (won't handle very indirect phrasing),
 * but it's free, private, instant, and works with no internet connection.
 */
data class ParsedCommand(
    val action: String,      // CALL, SMS, OPEN_APP, WEB_SEARCH, ALARM, FLASHLIGHT, WIFI, CODE, CHAT
    val target: String?,     // contact name / app name / number / search query / code description
    val message: String?,    // sms body, or the reply to speak for CHAT
    val time: String?,       // for ALARM, e.g. "07:00"
    val language: String? = null  // for CODE, e.g. "python", "java", "javascript"
)

object CommandProcessor {

    fun process(spokenText: String): ParsedCommand {
        val lower = spokenText.trim().lowercase()

        // --- CODE: "write <language> code for <description>", "code <description> in <language>",
        //           "generate <language> code for <description>", "write code for <description>" (defaults python)
        val codePatterns = listOf(
            Regex("""(?:write|generate) (?:a |an )?(\w[\w+#]*) code (?:for|to) (.+)"""),
            Regex("""code (.+) in (\w[\w+#]*)"""),
            Regex("""(?:write|generate) code (?:for|to) (.+)""")
        )
        codePatterns.getOrNull(0)?.find(lower)?.let {
            return ParsedCommand("CODE", it.groupValues[2].trim(), null, null, it.groupValues[1].trim())
        }
        codePatterns.getOrNull(1)?.find(lower)?.let {
            return ParsedCommand("CODE", it.groupValues[1].trim(), null, null, it.groupValues[2].trim())
        }
        codePatterns.getOrNull(2)?.find(lower)?.let {
            return ParsedCommand("CODE", it.groupValues[1].trim(), null, null, "python")
        }

        // --- GUIDE: opens the built-in strategy/combat guide screen
        if (lower.contains("strategy guide") || lower.contains("show guide") ||
            lower.contains("combat tips") || lower.contains("gluewall tips") ||
            lower.contains("gloo wall tips") || lower.contains("show tips")) {
            return ParsedCommand("GUIDE", null, null, null)
        }

        // --- REFLEX: launches the built-in reaction-time practice drill
        if (lower.contains("reflex") || lower.contains("reaction trainer") ||
            lower.contains("gluewall drill") || lower.contains("gloo wall drill")) {
            return ParsedCommand("REFLEX", null, null, null)
        }

        // --- CALL: "call <name/number>", "phone <name/number>", "dial <number>"
        matchAfter(lower, listOf("call ", "phone ", "dial "))?.let { target ->
            return ParsedCommand("CALL", target.trim(), null, null)
        }

        // --- SMS with a message body: "text <name> saying <message>"
        val smsPatterns = listOf(
            Regex("""(?:text|message|sms) (.+?) (?:saying|that says|:) (.+)"""),
            Regex("""send (?:a )?(?:text|message) to (.+?) (?:saying|that says|:) (.+)""")
        )
        for (pattern in smsPatterns) {
            val m = pattern.find(lower)
            if (m != null) {
                return ParsedCommand("SMS", m.groupValues[1].trim(), m.groupValues[2].trim(), null)
            }
        }
        // simpler form: "text <name>" with no message body
        matchAfter(lower, listOf("text ", "message ", "sms "))?.let { target ->
            return ParsedCommand("SMS", target.trim(), null, null)
        }

        // --- OPEN_APP: "open <app>", "launch <app>", "start <app>"
        matchAfter(lower, listOf("open ", "launch ", "start "))?.let { target ->
            return ParsedCommand("OPEN_APP", target.trim(), null, null)
        }

        // --- WEB_SEARCH: "search for <x>", "search <x>", "google <x>", "look up <x>"
        matchAfter(lower, listOf("search for ", "search ", "google ", "look up "))?.let { target ->
            return ParsedCommand("WEB_SEARCH", target.trim(), null, null)
        }

        // --- ALARM: "set alarm for 7am", "set an alarm for 7:30", "wake me up at 6"
        if (lower.contains("alarm") || lower.contains("wake me")) {
            val alarmMatch = Regex("""(\d{1,2})(?::(\d{2}))?\s*(am|pm)?""").find(lower)
            if (alarmMatch != null && alarmMatch.groupValues[1].isNotBlank()) {
                var hour = alarmMatch.groupValues[1].toInt()
                val minute = alarmMatch.groupValues[2].ifBlank { "00" }
                val ampm = alarmMatch.groupValues[3]
                if (ampm == "pm" && hour < 12) hour += 12
                if (ampm == "am" && hour == 12) hour = 0
                val time = String.format("%02d:%s", hour, minute)
                return ParsedCommand("ALARM", null, null, time)
            }
            return ParsedCommand("CHAT", null, "What time should I set the alarm for?", null)
        }

        // --- FLASHLIGHT: "turn on flashlight", "turn off the torch"
        if (lower.contains("flashlight") || lower.contains("torch")) {
            val off = lower.contains("off")
            return ParsedCommand("FLASHLIGHT", if (off) "off" else "on", null, null)
        }

        // --- WIFI: "turn on wifi", "wifi settings", "turn off wifi"
        if (lower.contains("wifi") || lower.contains("wi-fi")) {
            return ParsedCommand("WIFI", null, null, null)
        }

        // --- fallback: canned CHAT responses for common small talk
        return ParsedCommand("CHAT", null, chatFallback(lower), null)
    }

    /** Returns the text after a matching prefix keyword if it leads the command, else null. */
    private fun matchAfter(text: String, candidates: List<String>): String? {
        for (prefix in candidates) {
            if (text.startsWith(prefix)) {
                return text.substring(prefix.length)
            }
        }
        return null
    }

    private fun chatFallback(lower: String): String {
        return when {
            lower.contains("hello") || lower.startsWith("hi") -> "Hello! How can I help?"
            lower.contains("how are you") -> "Running smoothly, thanks for asking."
            lower.contains("thank") -> "You're welcome."
            else -> "I didn't recognize that as a command. Try things like \"call 12345\", " +
                "\"open camera\", \"search for pizza near me\", or \"set alarm for 7am\"."
        }
    }
}
