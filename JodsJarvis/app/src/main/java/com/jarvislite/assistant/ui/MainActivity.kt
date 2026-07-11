package com.jarvislite.assistant.ui

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.animation.LinearInterpolator
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.jarvislite.assistant.core.ActionExecutor
import com.jarvislite.assistant.core.CodeWriter
import com.jarvislite.assistant.core.CommandProcessor
import com.jarvislite.assistant.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tts: TextToSpeech

    private var ringAnimator: ObjectAnimator? = null
    private var pulseAnimator: ValueAnimator? = null

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val text = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (text != null) handleCommand(text) else {
            setStatus("DIDN'T CATCH THAT")
            stopPulse()
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* actions re-check permission before use anyway */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) tts.language = Locale.US
        }
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                runOnUiThread {
                    stopPulse()
                    setStatus("STANDING BY")
                }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                runOnUiThread {
                    stopPulse()
                    setStatus("STANDING BY")
                }
            }
        })

        requestNeededPermissions()
        startIdleRotation()

        binding.micButton.setOnClickListener { startListening() }
    }

    /** Slow continuous rotation of the targeting ring, always running — ambient HUD feel. */
    private fun startIdleRotation() {
        ringAnimator = ObjectAnimator.ofFloat(binding.ringView, "rotation", 0f, 360f).apply {
            duration = 8000
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator()
            start()
        }
    }

    /** Faster pulsing glow while listening / acting on a command. */
    private fun startPulse() {
        pulseAnimator?.cancel()
        pulseAnimator = ValueAnimator.ofFloat(1f, 1.15f).apply {
            duration = 500
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                val scale = it.animatedValue as Float
                binding.glowView.scaleX = scale
                binding.glowView.scaleY = scale
            }
            start()
        }
        ringAnimator?.duration = 1500 // speed up rotation while active
    }

    private fun stopPulse() {
        pulseAnimator?.cancel()
        pulseAnimator = null
        binding.glowView.scaleX = 1f
        binding.glowView.scaleY = 1f
        ringAnimator?.duration = 8000 // back to ambient idle speed
    }

    private fun requestNeededPermissions() {
        val needed = listOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CAMERA,
            Manifest.permission.READ_CONTACTS
        ).filter {
            ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isNotEmpty()) permissionLauncher.launch(needed.toTypedArray())
    }

    private fun startListening() {
        setStatus("LISTENING…")
        startPulse()
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your command...")
        }
        speechLauncher.launch(intent)
    }

    private fun handleCommand(spokenText: String) {
        log("> YOU: $spokenText")
        setStatus("PROCESSING…")
        // Fully offline: no network call, runs instantly on the main thread.
        val parsed = CommandProcessor.process(spokenText)

        if (parsed.action == "GUIDE") {
            log("> JARVIS: Opening strategy guide.")
            setStatus("STANDING BY")
            startActivity(Intent(this, StrategyGuideActivity::class.java))
            return
        }

        if (parsed.action == "REFLEX") {
            log("> JARVIS: Launching reflex trainer.")
            setStatus("STANDING BY")
            startActivity(Intent(this, ReflexTrainerActivity::class.java))
            return
        }

        if (parsed.action == "CODE") {
            // Only this action touches the network (free Gemini API, for code generation only).
            setStatus("WRITING CODE…")
            CoroutineScope(Dispatchers.Main).launch {
                val reply = CodeWriter.generateAndSave(this@MainActivity, parsed.target ?: "", parsed.language)
                log("> JARVIS: $reply")
                setStatus("RESPONDING…")
                speak(reply)
            }
            return
        }

        val reply = ActionExecutor.execute(this@MainActivity, parsed)
        log("> JARVIS: $reply")
        setStatus("RESPONDING…")
        speak(reply)
    }

    private fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "utterance_${System.currentTimeMillis()}")
    }

    private fun setStatus(text: String) {
        binding.statusText.text = text
    }

    private fun log(line: String) {
        binding.logText.append("\n\n$line")
    }

    override fun onDestroy() {
        ringAnimator?.cancel()
        pulseAnimator?.cancel()
        tts.shutdown()
        super.onDestroy()
    }
}
