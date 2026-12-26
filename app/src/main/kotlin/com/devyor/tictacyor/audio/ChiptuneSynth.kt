package com.devyor.tictacyor.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pure-Kotlin 8-bit chiptune synthesizer producing 16-bit mono PCM buffers.
 * Emulates classic NES/Game Boy channels: pulse (25%/50% duty), triangle bass, and LFSR noise.
 */
object ChiptuneSynth {

    const val SAMPLE_RATE = 22_050

    // MIDI note constants (C4 = 60)
    private const val REST = -1
    private const val A2 = 45
    private const val C3 = 48
    private const val D3 = 50
    private const val E3 = 52
    private const val F3 = 53
    private const val G3 = 55
    private const val A3 = 57
    private const val B3 = 59
    private const val C4 = 60
    private const val D4 = 62
    private const val E4 = 64
    private const val F4 = 65
    private const val G4 = 67
    private const val A4 = 69
    private const val B4 = 71
    private const val C5 = 72
    private const val CS5 = 73
    private const val D5 = 74
    private const val DS5 = 75
    private const val E5 = 76
    private const val F5 = 77
    private const val G5 = 79
    private const val A5 = 81
    private const val B5 = 83
    private const val C6 = 84
    private const val G6 = 91

    private enum class WaveType {
        PULSE_25,
        PULSE_50,
        TRIANGLE,
    }

    private data class ToneStep(
        val midiNote: Int,
        val durationMs: Int,
        val wave: WaveType = WaveType.PULSE_25,
        val volume: Double = 0.55,
    )

    internal fun midiToFreq(midiNote: Int): Double {
        return 440.0 * 2.0.pow((midiNote - 69) / 12.0)
    }

    private fun sampleWave(phase: Double, wave: WaveType): Double {
        val p = phase - phase.toLong()
        return when (wave) {
            WaveType.PULSE_25 -> if (p < 0.25) 1.0 else -1.0
            WaveType.PULSE_50 -> if (p < 0.50) 1.0 else -1.0
            WaveType.TRIANGLE -> 4.0 * abs(p - 0.5) - 1.0
        }
    }

    private fun toPcm16(sample: Double): Short {
        val clamped = sample.coerceIn(-0.98, 0.98)
        return (clamped * Short.MAX_VALUE).roundToInt().toShort()
    }

    private fun renderSequence(steps: List<ToneStep>): ShortArray {
        val totalSamples = steps.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
        val output = ShortArray(totalSamples)
        var offset = 0

        for (step in steps) {
            val count = (SAMPLE_RATE * step.durationMs) / 1000
            if (step.midiNote == REST || count <= 0) {
                offset += count
                continue
            }
            val freq = midiToFreq(step.midiNote)
            val attackSamples = (SAMPLE_RATE * 0.004).toInt().coerceAtLeast(1)
            val releaseSamples = (count * 0.25).toInt().coerceAtLeast(1)
            var phase = 0.0
            val phaseInc = freq / SAMPLE_RATE

            for (i in 0 until count) {
                val env = when {
                    i < attackSamples -> i.toDouble() / attackSamples
                    i > count - releaseSamples -> (count - i).toDouble() / releaseSamples
                    else -> 1.0
                }
                val value = sampleWave(phase, step.wave) * step.volume * env
                output[offset + i] = toPcm16(value)
                phase += phaseInc
            }
            offset += count
        }
        return output
    }

    /** Crisp ascending cyan blip when X places a mark. */
    fun generatePlaceX(): ShortArray = renderSequence(
        listOf(
            ToneStep(E5, 42, WaveType.PULSE_25, 0.50),
            ToneStep(A5, 58, WaveType.PULSE_25, 0.55),
        ),
    )

    /** Warm distinct magenta boop when O (or AI) places a mark. */
    fun generatePlaceO(): ShortArray = renderSequence(
        listOf(
            ToneStep(D5, 42, WaveType.PULSE_50, 0.48),
            ToneStep(B4, 58, WaveType.PULSE_50, 0.52),
        ),
    )

    /** Snappy arcade microswitch UI click. */
    fun generateUiClick(): ShortArray = renderSequence(
        listOf(
            ToneStep(C6, 24, WaveType.PULSE_25, 0.42),
            ToneStep(G6, 26, WaveType.PULSE_25, 0.35),
        ),
    )

    /** Classic arcade coin/start arpeggio when entering a game mode. */
    fun generateStartGame(): ShortArray = renderSequence(
        listOf(
            ToneStep(C5, 55, WaveType.PULSE_25, 0.48),
            ToneStep(E5, 55, WaveType.PULSE_25, 0.50),
            ToneStep(G5, 55, WaveType.PULSE_25, 0.52),
            ToneStep(C6, 130, WaveType.PULSE_25, 0.58),
        ),
    )

    /** Joyful 8-bit victory fanfare with lead + triangle bass. */
    fun generateVictory(): ShortArray {
        val lead = listOf(
            ToneStep(C5, 95, WaveType.PULSE_25, 0.46),
            ToneStep(E5, 95, WaveType.PULSE_25, 0.48),
            ToneStep(G5, 95, WaveType.PULSE_25, 0.50),
            ToneStep(C6, 170, WaveType.PULSE_25, 0.56),
            ToneStep(G5, 90, WaveType.PULSE_25, 0.46),
            ToneStep(C6, 260, WaveType.PULSE_25, 0.58),
        )
        val bass = listOf(
            ToneStep(C4, 190, WaveType.TRIANGLE, 0.38),
            ToneStep(G3, 95, WaveType.TRIANGLE, 0.38),
            ToneStep(C4, 170, WaveType.TRIANGLE, 0.42),
            ToneStep(G3, 90, WaveType.TRIANGLE, 0.38),
            ToneStep(C4, 260, WaveType.TRIANGLE, 0.44),
        )
        return mixBuffers(renderSequence(lead), renderSequence(bass))
    }

    /** Classic descending 8-bit defeat cadence when the AI wins. */
    fun generateDefeat(): ShortArray = renderSequence(
        listOf(
            ToneStep(E5, 110, WaveType.PULSE_50, 0.46),
            ToneStep(DS5, 110, WaveType.PULSE_50, 0.44),
            ToneStep(D5, 110, WaveType.PULSE_50, 0.42),
            ToneStep(CS5, 110, WaveType.PULSE_50, 0.40),
            ToneStep(C5, 240, WaveType.PULSE_50, 0.44),
        ),
    )

    /** Neutral retro tie cadence. */
    fun generateDraw(): ShortArray = renderSequence(
        listOf(
            ToneStep(G4, 95, WaveType.PULSE_50, 0.45),
            ToneStep(F4, 95, WaveType.PULSE_50, 0.42),
            ToneStep(G4, 180, WaveType.PULSE_50, 0.46),
        ),
    )

    /** Quick descending retro frequency sweep for score reset. */
    fun generateReset(): ShortArray {
        val durationMs = 140
        val count = (SAMPLE_RATE * durationMs) / 1000
        val output = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = 880.0 * (1.0 - 0.65 * t)
            val env = 1.0 - t * 0.7
            output[i] = toPcm16(sampleWave(phase, WaveType.PULSE_25) * 0.44 * env)
            phase += freq / SAMPLE_RATE
        }
        return output
    }

    /**
     * Generates a seamless 64-step (~13.7s) upbeat 8-bit arcade loop with:
     * - Lead melody (25% pulse)
     * - Harmony arpeggio (50% pulse)
     * - Walking bassline (NES triangle)
     * - Soft retro percussion (LFSR noise + kick)
     */
    fun generateBgmLoop(): ShortArray {
        val stepDurationSec = 60.0 / 140.0 / 2.0 // 140 BPM eighth notes (~0.214s/step)
        val samplesPerStep = (SAMPLE_RATE * stepDurationSec).roundToInt()

        // 64 eighth-note steps (8 bars of 4/4): C - G - Am - F | C - G - F - G
        val leadNotes = intArrayOf(
            // Bar 1 (C)
            E5, G5, C6, G5, E5, G5, E5, D5,
            // Bar 2 (G)
            D5, G5, B5, G5, D5, G5, F5, D5,
            // Bar 3 (Am)
            C5, E5, A5, E5, C5, E5, G5, E5,
            // Bar 4 (F)
            F5, A5, G5, F5, E5, D5, C5, REST,
            // Bar 5 (C)
            E5, G5, C6, E5, G5, C6, B5, G5,
            // Bar 6 (G)
            D5, G5, B5, A5, G5, F5, E5, D5,
            // Bar 7 (F)
            C5, F5, A5, F5, C5, F5, A5, G5,
            // Bar 8 (G -> turnaround)
            G5, F5, E5, D5, B4, D5, G5, REST,
        )

        val harmonyNotes = intArrayOf(
            // Bar 1 (C)
            C4, E4, G4, E4, C4, E4, G4, E4,
            // Bar 2 (G)
            B3, D4, G4, D4, B3, D4, G4, D4,
            // Bar 3 (Am)
            A3, C4, E4, C4, A3, C4, E4, C4,
            // Bar 4 (F)
            A3, C4, F4, C4, A3, C4, F4, REST,
            // Bar 5 (C)
            C4, E4, G4, E4, C4, E4, G4, E4,
            // Bar 6 (G)
            B3, D4, G4, D4, B3, D4, G4, D4,
            // Bar 7 (F)
            A3, C4, F4, C4, A3, C4, F4, C4,
            // Bar 8 (G)
            B3, D4, G4, D4, B3, D4, G4, REST,
        )

        val bassNotes = intArrayOf(
            // Bar 1 (C)
            C3, REST, G3, REST, C3, REST, G3, E3,
            // Bar 2 (G)
            G3, REST, D3, REST, G3, REST, D3, F3,
            // Bar 3 (Am)
            A2, REST, E3, REST, A2, REST, E3, G3,
            // Bar 4 (F)
            F3, REST, C3, REST, F3, REST, G3, REST,
            // Bar 5 (C)
            C3, REST, G3, REST, C3, REST, E3, G3,
            // Bar 6 (G)
            G3, REST, D3, REST, G3, REST, B3, G3,
            // Bar 7 (F)
            F3, REST, C3, REST, F3, REST, A3, F3,
            // Bar 8 (G)
            G3, REST, D3, REST, G3, D3, G3, REST,
        )

        val totalSteps = leadNotes.size
        val output = ShortArray(totalSteps * samplesPerStep)

        var leadPhase = 0.0
        var harmPhase = 0.0
        var bassPhase = 0.0
        var lfsr = 0x7FFF // 15-bit LFSR for authentic retro noise

        for (step in 0 until totalSteps) {
            val leadMidi = leadNotes[step]
            val harmMidi = harmonyNotes[step]
            val bassMidi = bassNotes[step]

            val leadInc = if (leadMidi != REST) midiToFreq(leadMidi) / SAMPLE_RATE else 0.0
            val harmInc = if (harmMidi != REST) midiToFreq(harmMidi) / SAMPLE_RATE else 0.0
            val bassInc = if (bassMidi != REST) midiToFreq(bassMidi) / SAMPLE_RATE else 0.0

            val isKick = step % 4 == 0
            val isSnare = step % 4 == 2
            val isHat = step % 2 == 1

            val baseIdx = step * samplesPerStep
            for (i in 0 until samplesPerStep) {
                val t = i.toDouble() / samplesPerStep
                var mix = 0.0

                // Channel 1: Lead pulse (crisp staccato arcade feel)
                if (leadInc > 0.0) {
                    val env = when {
                        t < 0.03 -> t / 0.03
                        t < 0.72 -> 1.0 - (t - 0.03) * 0.35
                        t < 0.85 -> (0.85 - t) / 0.13 * 0.75
                        else -> 0.0
                    }
                    mix += sampleWave(leadPhase, WaveType.PULSE_25) * 0.14 * env
                    leadPhase += leadInc
                }

                // Channel 2: Soft harmony pulse
                if (harmInc > 0.0) {
                    val env = if (t < 0.65) (1.0 - t * 0.5) else 0.0
                    mix += sampleWave(harmPhase, WaveType.PULSE_50) * 0.065 * env
                    harmPhase += harmInc
                }

                // Channel 3: NES triangle bass
                if (bassInc > 0.0) {
                    val env = if (t < 0.88) 1.0 else (1.0 - t) / 0.12
                    mix += sampleWave(bassPhase, WaveType.TRIANGLE) * 0.17 * env
                    bassPhase += bassInc
                }

                // Channel 4: Subtle retro percussion
                if (isKick && i < (SAMPLE_RATE * 0.045)) {
                    val kt = i.toDouble() / (SAMPLE_RATE * 0.045)
                    val kickFreq = 135.0 * (1.0 - kt * 0.7)
                    val kickEnv = 1.0 - kt
                    mix += sin(2.0 * PI * kickFreq * i / SAMPLE_RATE) * 0.12 * kickEnv
                }
                if ((isSnare && i < (SAMPLE_RATE * 0.055)) || (isHat && i < (SAMPLE_RATE * 0.018))) {
                    if (i % 4 == 0) {
                        val bit = ((lfsr shr 0) xor (lfsr shr 1)) and 1
                        lfsr = (lfsr shr 1) or (bit shl 14)
                    }
                    val noise = if ((lfsr and 1) == 1) 1.0 else -1.0
                    if (isSnare) {
                        val st = i.toDouble() / (SAMPLE_RATE * 0.055)
                        mix += noise * 0.055 * (1.0 - st)
                    } else {
                        val ht = i.toDouble() / (SAMPLE_RATE * 0.018)
                        mix += noise * 0.028 * (1.0 - ht)
                    }
                }

                output[baseIdx + i] = toPcm16(mix)
            }
        }

        return output
    }

    private fun mixBuffers(a: ShortArray, b: ShortArray): ShortArray {
        val size = maxOf(a.size, b.size)
        return ShortArray(size) { i ->
            val sa = if (i < a.size) a[i].toInt() else 0
            val sb = if (i < b.size) b[i].toInt() else 0
            (sa + sb).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }
}
