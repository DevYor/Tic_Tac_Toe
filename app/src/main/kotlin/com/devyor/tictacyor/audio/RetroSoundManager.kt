package com.devyor.tictacyor.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Native Android 8-bit audio engine powered by [AudioTrack] and [ChiptuneSynth].
 * - Streams a pre-synthesized seamless chiptune BGM loop on a background thread.
 * - Plays low-latency pre-synthesized retro SFX on a small worker pool.
 * - Persists the user's sound preference and respects Activity pause/resume lifecycle.
 */
class RetroSoundManager(context: Context) : RetroAudioController {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile
    private var _isSoundEnabled: Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)

    override val isSoundEnabled: Boolean
        get() = _isSoundEnabled

    private val isForeground = AtomicBoolean(false)
    private val isReleased = AtomicBoolean(false)
    private val isBgmRunning = AtomicBoolean(false)

    private var bgmThread: Thread? = null
    private val sfxExecutor: ExecutorService = Executors.newFixedThreadPool(3)

    // Pre-synthesized buffers (generated lazily once on background threads)
    private val bgmBuffer: ShortArray by lazy { ChiptuneSynth.generateBgmLoop() }
    private val sfxPlaceX: ShortArray by lazy { ChiptuneSynth.generatePlaceX() }
    private val sfxPlaceO: ShortArray by lazy { ChiptuneSynth.generatePlaceO() }
    private val sfxUiClick: ShortArray by lazy { ChiptuneSynth.generateUiClick() }
    private val sfxStartGame: ShortArray by lazy { ChiptuneSynth.generateStartGame() }
    private val sfxVictory: ShortArray by lazy { ChiptuneSynth.generateVictory() }
    private val sfxDefeat: ShortArray by lazy { ChiptuneSynth.generateDefeat() }
    private val sfxDraw: ShortArray by lazy { ChiptuneSynth.generateDraw() }
    private val sfxReset: ShortArray by lazy { ChiptuneSynth.generateReset() }

    init {
        // Warm up SFX buffers in the background so the first tap has zero delay
        sfxExecutor.execute {
            sfxPlaceX
            sfxPlaceO
            sfxUiClick
            sfxStartGame
            sfxVictory
            sfxDefeat
            sfxDraw
            sfxReset
        }
    }

    override fun setSoundEnabled(enabled: Boolean) {
        if (_isSoundEnabled == enabled) return
        _isSoundEnabled = enabled
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
        if (enabled && isForeground.get() && !isReleased.get()) {
            startBgmIfNeeded()
        } else {
            stopBgm()
        }
    }

    fun onResume() {
        if (isReleased.get()) return
        isForeground.set(true)
        if (_isSoundEnabled) {
            startBgmIfNeeded()
        }
    }

    fun onPause() {
        isForeground.set(false)
        stopBgm()
    }

    fun release() {
        if (isReleased.getAndSet(true)) return
        isForeground.set(false)
        stopBgm()
        sfxExecutor.shutdownNow()
    }

    override fun playPlaceX() = playSfx { sfxPlaceX }
    override fun playPlaceO() = playSfx { sfxPlaceO }
    override fun playUiClick() = playSfx { sfxUiClick }
    override fun playStartGame() = playSfx { sfxStartGame }
    override fun playVictory() = playSfx { sfxVictory }
    override fun playDefeat() = playSfx { sfxDefeat }
    override fun playDraw() = playSfx { sfxDraw }
    override fun playReset() = playSfx { sfxReset }

    private fun playSfx(bufferProvider: () -> ShortArray) {
        if (!_isSoundEnabled || isReleased.get()) return
        try {
            sfxExecutor.execute {
                if (!_isSoundEnabled || isReleased.get()) return@execute
                val data = bufferProvider()
                if (data.isEmpty()) return@execute
                playStaticBuffer(data)
            }
        } catch (_: Exception) {
            // Executor already shut down
        }
    }

    private fun playStaticBuffer(data: ShortArray) {
        var track: AudioTrack? = null
        try {
            val byteSize = data.size * 2
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(ChiptuneSynth.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(data, 0, data.size)
            track.play()

            val durationMs = (data.size * 1000L) / ChiptuneSynth.SAMPLE_RATE + 40L
            Thread.sleep(durationMs)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        } catch (_: Exception) {
            // Ignore audio hardware failures on headless devices/emulators
        } finally {
            try {
                track?.stop()
            } catch (_: Exception) {
            }
            try {
                track?.release()
            } catch (_: Exception) {
            }
        }
    }

    @Synchronized
    private fun startBgmIfNeeded() {
        if (isBgmRunning.get() || isReleased.get() || !_isSoundEnabled) return
        isBgmRunning.set(true)

        val thread = Thread({
            var track: AudioTrack? = null
            try {
                val loop = bgmBuffer
                val minBufBytes = AudioTrack.getMinBufferSize(
                    ChiptuneSynth.SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(CHUNK_SAMPLES * 4)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(ChiptuneSynth.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(minBufBytes * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()

                var cursor = 0
                while (isBgmRunning.get() && _isSoundEnabled && !isReleased.get() && !Thread.currentThread().isInterrupted) {
                    val remaining = loop.size - cursor
                    val toWrite = minOf(CHUNK_SAMPLES, remaining)
                    val written = track.write(loop, cursor, toWrite)
                    if (written < 0) break
                    cursor = (cursor + written) % loop.size
                }
            } catch (_: Exception) {
                // Ignore audio errors on devices without audio output
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.stop()
                } catch (_: Exception) {
                }
                try {
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }, "TicTacYor-BGM")
        thread.isDaemon = true
        bgmThread = thread
        thread.start()
    }

    @Synchronized
    private fun stopBgm() {
        isBgmRunning.set(false)
        bgmThread?.interrupt()
        bgmThread = null
    }

    companion object {
        private const val PREFS_NAME = "tictacyor_audio_prefs"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val CHUNK_SAMPLES = 1024
    }
}
