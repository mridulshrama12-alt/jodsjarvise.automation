package com.jarvislite.assistant.ui

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.jarvislite.assistant.R
import com.jarvislite.assistant.databinding.ActivityReflexBinding
import kotlin.random.Random

/**
 * A practice drill: waits a random delay, fires a visual + audio cue (simulating
 * an in-game gunfire moment), then measures how fast the user taps in response.
 * Purely a personal reflex trainer — it takes no automated action in any game.
 */
class ReflexTrainerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReflexBinding
    private val handler = Handler(Looper.getMainLooper())
    private var cueTimeMs: Long = 0L
    private var waitingForCue = true
    private var roundActive = false
    private var bestMs: Long = Long.MAX_VALUE

    private val prefs by lazy { getSharedPreferences("jods_jarvis_prefs", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReflexBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bestMs = prefs.getLong("reflex_best_ms", Long.MAX_VALUE)
        updateBestText()

        binding.reflexRoot.setOnClickListener { onTap() }

        startRound()
    }

    private fun startRound() {
        waitingForCue = true
        roundActive = true
        binding.reflexCue.text = "GET READY…"
        binding.reflexResult.text = ""
        binding.reflexRoot.setBackgroundColor(resources.getColor(R.color.hud_bg, theme))

        val delay = Random.nextLong(1500, 4500)
        handler.postDelayed({
            if (roundActive) fireCue()
        }, delay)
    }

    private fun fireCue() {
        waitingForCue = false
        cueTimeMs = System.currentTimeMillis()
        binding.reflexCue.text = "FIRE!"
        binding.reflexRoot.setBackgroundColor(0xFFB00020.toInt())

        val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        tone.startTone(ToneGenerator.TONE_CDMA_PIP, 150)
    }

    private fun onTap() {
        if (waitingForCue) {
            // Tapped too early
            binding.reflexCue.text = "TOO EARLY"
            binding.reflexResult.text = "Wait for the cue next time."
            roundActive = false
            handler.postDelayed({ startRound() }, 1200)
            return
        }

        if (!roundActive) {
            startRound()
            return
        }

        val reaction = System.currentTimeMillis() - cueTimeMs
        roundActive = false
        binding.reflexResult.text = "REACTION: ${reaction} ms"

        if (reaction < bestMs) {
            bestMs = reaction
            prefs.edit().putLong("reflex_best_ms", bestMs).apply()
            binding.reflexResult.text = "REACTION: ${reaction} ms — NEW BEST!"
        }
        updateBestText()
        binding.reflexCue.text = "TAP TO GO AGAIN"
    }

    private fun updateBestText() {
        binding.reflexBest.text = if (bestMs == Long.MAX_VALUE) "BEST: —" else "BEST: ${bestMs} ms"
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
