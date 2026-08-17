package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.example.model.AttackType
import kotlinx.coroutines.*
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sin

/**
 * High-performance low-latency procedural arcade audio synthesizer for SFX and BGM.
 */
class SoundEngine {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    
    var isSfxEnabled: Boolean = true
    var isBgmEnabled: Boolean = true

    private val isBgmPlaying = AtomicBoolean(false)
    private var bgmJob: Job? = null
    private var bgmTrack: AudioTrack? = null

    // ─────────────────────────────────────────────────────────────
    // SOUND EFFECTS (SFX)
    // ─────────────────────────────────────────────────────────────

    fun playJump() {
        if (!isSfxEnabled) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 120
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    // Rising sweep
                    val freq = 160.0 + (t / (durationMs / 1000.0)) * 260.0
                    val envelope = (1.0 - (i.toDouble() / numSamples)) * 0.8
                    val sine = sin(2.0 * Math.PI * freq * t)
                    buffer[i] = (sine * envelope * Short.MAX_VALUE * 0.45).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                Log.d("SoundEngine", "Jump SFX error: ${e.message}")
            }
        }
    }

    fun playAttackSwing(attackType: AttackType) {
        if (!isSfxEnabled) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = if (attackType.isSuper) 200 else 90
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(numSamples)
                val baseFreq = when (attackType) {
                    AttackType.JAB -> 350.0
                    AttackType.PUNCH -> 300.0
                    AttackType.KICK -> 250.0
                    AttackType.CROSS -> 280.0
                    AttackType.UPPERCUT -> 220.0
                    AttackType.ROUNDHOUSE -> 200.0
                    AttackType.HEADBUTT -> 180.0
                    AttackType.SPECIAL -> 420.0
                }

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = baseFreq * (1.0 - t * 3.0).coerceAtLeast(0.1)
                    val envelope = (1.0 - (i.toDouble() / numSamples))
                    val sine = sin(2.0 * Math.PI * freq * t)
                    val whoosh = (Math.random() * 2.0 - 1.0) * 0.35
                    buffer[i] = ((sine * 0.65 + whoosh) * envelope * Short.MAX_VALUE * 0.4).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                Log.d("SoundEngine", "Swing SFX error: ${e.message}")
            }
        }
    }

    fun playHit(heavy: Boolean = false) {
        if (!isSfxEnabled) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = if (heavy) 140 else 90
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(numSamples)
                val baseFreq = if (heavy) 110.0 else 210.0

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = baseFreq * (1.0 - t * 4).coerceAtLeast(0.1)
                    val envelope = (1.0 - (i.toDouble() / numSamples))
                    val sine = sin(2.0 * Math.PI * freq * t)
                    val noise = (Math.random() * 2.0 - 1.0) * 0.45
                    buffer[i] = ((sine + noise) * envelope * Short.MAX_VALUE * 0.6).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                Log.d("SoundEngine", "Hit SFX error: ${e.message}")
            }
        }
    }

    fun playBlock() {
        if (!isSfxEnabled) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 90
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = 480.0 * (1.0 - t * 2)
                    val envelope = (1.0 - (i.toDouble() / numSamples))
                    val sine = sin(2.0 * Math.PI * freq * t)
                    buffer[i] = (sine * envelope * Short.MAX_VALUE * 0.45).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                Log.d("SoundEngine", "Block SFX error: ${e.message}")
            }
        }
    }

    fun playSpecial() {
        if (!isSfxEnabled) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 400
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = 180.0 + (i.toDouble() / numSamples) * 650.0
                    val envelope = (1.0 - (i.toDouble() / numSamples))
                    val sine = sin(2.0 * Math.PI * freq * t)
                    val wobble = sin(2.0 * Math.PI * 18.0 * t)
                    buffer[i] = (sine * (0.65 + 0.35 * wobble) * envelope * Short.MAX_VALUE * 0.7).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                Log.d("SoundEngine", "Special SFX error: ${e.message}")
            }
        }
    }

    fun playKo() {
        if (!isSfxEnabled) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 500
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = 110.0 * (1.0 - t * 0.8)
                    val envelope = (1.0 - (i.toDouble() / numSamples))
                    val sine = sin(2.0 * Math.PI * freq * t)
                    val sub = sin(2.0 * Math.PI * (freq * 0.5) * t)
                    buffer[i] = ((sine * 0.7 + sub * 0.3) * envelope * Short.MAX_VALUE * 0.8).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                Log.d("SoundEngine", "KO SFX error: ${e.message}")
            }
        }
    }

    fun playVictory() {
        if (!isSfxEnabled) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 600
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(numSamples)

                val notes = doubleArrayOf(330.0, 440.0, 554.0, 659.0) // E, A, C#, E
                val noteDuration = numSamples / notes.size

                for (i in 0 until numSamples) {
                    val noteIdx = (i / noteDuration).coerceIn(0, notes.size - 1)
                    val localI = i % noteDuration
                    val t = localI.toDouble() / sampleRate
                    val freq = notes[noteIdx]
                    val envelope = (1.0 - (localI.toDouble() / noteDuration))
                    val sine = sin(2.0 * Math.PI * freq * t)
                    buffer[i] = (sine * envelope * Short.MAX_VALUE * 0.55).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                Log.d("SoundEngine", "Victory SFX error: ${e.message}")
            }
        }
    }

    fun playMenuClick() {
        if (!isSfxEnabled) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 45
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = 580.0
                    val envelope = (1.0 - (i.toDouble() / numSamples))
                    val sine = sin(2.0 * Math.PI * freq * t)
                    buffer[i] = (sine * envelope * Short.MAX_VALUE * 0.3).toInt().toShort()
                }
                playBuffer(buffer, sampleRate)
            } catch (e: Exception) {
                Log.d("SoundEngine", "Menu SFX error: ${e.message}")
            }
        }
    }

    private fun playBuffer(buffer: ShortArray, sampleRate: Int) {
        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack.write(buffer, 0, buffer.size)
        audioTrack.play()
        audioTrack.release()
    }

    // ─────────────────────────────────────────────────────────────
    // BACKGROUND MUSIC (BGM) PROCEDURAL LOOP ENGINE
    // ─────────────────────────────────────────────────────────────

    fun startBgm() {
        if (!isBgmEnabled || isBgmPlaying.get()) return
        isBgmPlaying.set(true)

        bgmJob = scope.launch {
            val sampleRate = 22050
            val bpm = 130
            val stepDurationMs = (60_000 / bpm) / 4 // 16th note in ms (~115ms)
            val samplesPerStep = (sampleRate * (stepDurationMs / 1000.0)).toInt()
            val totalSteps = 32
            val loopSamples = samplesPerStep * totalSteps
            val loopBuffer = ShortArray(loopSamples)

            // Bassline scale frequencies (A minor / Arcade pentatonic)
            val bassNotes = doubleArrayOf(
                110.0, 110.0, 130.8, 110.0, 146.8, 130.8, 110.0, 164.8,
                110.0, 110.0, 130.8, 110.0, 196.0, 164.8, 146.8, 130.8,
                98.0, 98.0, 110.0, 123.4, 130.8, 110.0, 98.0, 110.0,
                110.0, 130.8, 146.8, 164.8, 196.0, 164.8, 146.8, 130.8
            )

            // Melody synth frequencies
            val melodyNotes = doubleArrayOf(
                440.0, 0.0, 523.25, 0.0, 659.25, 587.33, 523.25, 0.0,
                440.0, 440.0, 0.0, 523.25, 783.99, 0.0, 659.25, 587.33,
                392.0, 0.0, 440.0, 523.25, 587.33, 0.0, 440.0, 0.0,
                523.25, 659.25, 783.99, 880.0, 783.99, 659.25, 587.33, 523.25
            )

            // Generate full 32-step loop
            for (step in 0 until totalSteps) {
                val stepOffset = step * samplesPerStep
                val bassFreq = bassNotes[step]
                val melFreq = melodyNotes[step]
                val isKick = (step % 4 == 0)
                val isSnare = (step % 8 == 4)
                val isHiHat = (step % 2 == 1)

                for (s in 0 until samplesPerStep) {
                    val globalIndex = stepOffset + s
                    val t = s.toDouble() / sampleRate
                    var mixedSample = 0.0

                    // 1. Bassline (Sawtooth-like)
                    if (bassFreq > 0) {
                        val env = (1.0 - (s.toDouble() / samplesPerStep) * 0.8)
                        val sine = sin(2.0 * Math.PI * bassFreq * t)
                        val sub = sin(2.0 * Math.PI * (bassFreq * 2.0) * t) * 0.4
                        mixedSample += (sine + sub) * env * 0.35
                    }

                    // 2. Melody Lead
                    if (melFreq > 0) {
                        val env = (1.0 - (s.toDouble() / samplesPerStep) * 0.6)
                        val sine = sin(2.0 * Math.PI * melFreq * t)
                        val harmonic = sin(2.0 * Math.PI * (melFreq * 1.5) * t) * 0.25
                        mixedSample += (sine + harmonic) * env * 0.22
                    }

                    // 3. Drums (Kick)
                    if (isKick && s < samplesPerStep / 2) {
                        val kickEnv = (1.0 - (s.toDouble() / (samplesPerStep / 2)))
                        val kickFreq = 120.0 * kickEnv.coerceAtLeast(0.1)
                        mixedSample += sin(2.0 * Math.PI * kickFreq * t) * kickEnv * 0.4
                    }

                    // 4. Snare
                    if (isSnare && s < samplesPerStep / 2) {
                        val snareEnv = (1.0 - (s.toDouble() / (samplesPerStep / 2)))
                        val noise = (Math.random() * 2.0 - 1.0) * 0.35
                        mixedSample += noise * snareEnv
                    }

                    // 5. Hi-Hat
                    if (isHiHat && s < samplesPerStep / 4) {
                        val hatEnv = (1.0 - (s.toDouble() / (samplesPerStep / 4)))
                        val noise = (Math.random() * 2.0 - 1.0) * 0.18
                        mixedSample += noise * hatEnv
                    }

                    loopBuffer[globalIndex] = (mixedSample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.45).toInt().toShort()
                }
            }

            try {
                val minBufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufferSize = maxOf(minBufferSize, loopSamples * 2)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                bgmTrack = track
                track.play()

                while (isActive && isBgmPlaying.get()) {
                    track.write(loopBuffer, 0, loopBuffer.size)
                }

                track.stop()
                track.release()
                bgmTrack = null
            } catch (e: Exception) {
                Log.d("SoundEngine", "BGM stream stopped: ${e.message}")
            }
        }
    }

    fun stopBgm() {
        isBgmPlaying.set(false)
        bgmJob?.cancel()
        bgmJob = null
        try {
            bgmTrack?.stop()
            bgmTrack?.release()
        } catch (e: Exception) {
            // Ignored
        }
        bgmTrack = null
    }

    fun toggleBgm(): Boolean {
        isBgmEnabled = !isBgmEnabled
        if (isBgmEnabled) {
            startBgm()
        } else {
            stopBgm()
        }
        return isBgmEnabled
    }

    fun toggleSfx(): Boolean {
        isSfxEnabled = !isSfxEnabled
        return isSfxEnabled
    }
}
