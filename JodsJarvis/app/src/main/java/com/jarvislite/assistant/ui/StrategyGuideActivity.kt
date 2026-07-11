package com.jarvislite.assistant.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.jarvislite.assistant.databinding.ActivityGuideBinding

class StrategyGuideActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityGuideBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.guideText.text = GUIDE_TEXT
    }

    companion object {
        private const val GUIDE_TEXT = """
1. SENSITIVITY & CONTROLS
General:      90-100
Red Dot:      slightly below General
2x Scope:     ~85% of Red Dot
4x Scope:     lower again
Sniper Scope: 30-60 (precision over speed)
Free Look:    70-80

Tune it in Training Mode, one slider at a
time. Only take a change into ranked once
it feels automatic.

Gyroscope: set to "Scope On" rather than
always-on for steadier running + fine
recoil control while aiming.

------------------------------------------

2. GLOO WALL TIMING & POSITIONING
- Wall BETWEEN you and the gunfire, not
  on top of your own feet.
- Peek-and-wall: bait a shot, then wall as
  you retreat.
- Pre-place at choke points before a fight
  you already expect.
- Save 1-2 walls for the final circle.

Vs Shotguns: wall the instant you hear the
first shot.
Vs SMG/AR: even a late wall breaks their
spray pattern.
Vs Snipers: reposition before their second
shot, not after.

------------------------------------------

3. REFLEX TRAINING
Say "start reflex trainer" for the built-in
drill: random delay, then a cue - tap the
instant you see/hear it. Do 10-15 reps per
session. Most players plateau ~180-220ms
with practice; pro level is often sub-150ms.

------------------------------------------

4. FIGHT-WINNING TECHNIQUE
- Sound before sight: react to audio cues,
  don't wait to visually confirm.
- Always know your nearest high ground
  before a fight starts.
- If a fight runs long, assume a third
  squad is rotating in.
- Carry one close-range + one mid/long
  weapon, not two of the same type.
- Disengage behind cover before healing,
  never heal in the open.
- Rotate early - most avoidable deaths
  happen from being caught in the zone.

------------------------------------------
This guide is for practicing YOUR OWN
reactions and decisions. It does not
automate or play any match for you.
"""
    }
}
