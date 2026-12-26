package com.devyor.tictacyor.audio

/**
 * Abstraction for retro 8-bit music and SFX playback so Compose previews and tests
 * can run cleanly without Android audio hardware.
 */
interface RetroAudioController {
    val isSoundEnabled: Boolean
    fun setSoundEnabled(enabled: Boolean)
    fun playPlaceX()
    fun playPlaceO()
    fun playUiClick()
    fun playStartGame()
    fun playVictory()
    fun playDefeat()
    fun playDraw()
    fun playReset()
}

object NoOpRetroAudioController : RetroAudioController {
    override val isSoundEnabled: Boolean = true
    override fun setSoundEnabled(enabled: Boolean) = Unit
    override fun playPlaceX() = Unit
    override fun playPlaceO() = Unit
    override fun playUiClick() = Unit
    override fun playStartGame() = Unit
    override fun playVictory() = Unit
    override fun playDefeat() = Unit
    override fun playDraw() = Unit
    override fun playReset() = Unit
}
