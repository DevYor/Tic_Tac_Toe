package com.devyor.tictacyor.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChiptuneSynthTest {

    @Test
    fun midiToFreq_a4Is440Hz() {
        assertEquals(440.0, ChiptuneSynth.midiToFreq(69), 0.01)
        assertEquals(261.63, ChiptuneSynth.midiToFreq(60), 0.05)
    }

    @Test
    fun allSfxBuffers_areNonEmptyAndAudible() {
        val buffers = listOf(
            ChiptuneSynth.generatePlaceX(),
            ChiptuneSynth.generatePlaceO(),
            ChiptuneSynth.generateUiClick(),
            ChiptuneSynth.generateStartGame(),
            ChiptuneSynth.generateVictory(),
            ChiptuneSynth.generateDefeat(),
            ChiptuneSynth.generateDraw(),
            ChiptuneSynth.generateReset(),
        )

        for (buffer in buffers) {
            assertTrue("Buffer should not be empty", buffer.isNotEmpty())
            assertTrue("Buffer should contain audible waveform", buffer.any { it != 0.toShort() })
        }
    }

    @Test
    fun bgmLoop_hasExpectedDurationAndDynamicRange() {
        val bgm = ChiptuneSynth.generateBgmLoop()
        val durationSeconds = bgm.size.toDouble() / ChiptuneSynth.SAMPLE_RATE
        assertTrue("BGM loop should be between 10s and 20s, was $durationSeconds", durationSeconds in 10.0..20.0)
        assertTrue("BGM should contain audible samples", bgm.any { it > 1000 })
        assertTrue("BGM should contain negative samples", bgm.any { it < -1000 })
    }
}
