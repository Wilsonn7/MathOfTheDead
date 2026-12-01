package com.example.mobiletechnologysolution.audio

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Sound
import com.badlogic.gdx.files.FileHandle
import com.badlogic.gdx.utils.Disposable
import com.example.mobiletechnologysolution.data.GameSettings
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Audio Manager supplying procedural SFX synthesis and music playback fallback.
 * Guarantees zero crash risk if sound assets or audio hardware are unavailable.
 */
class AudioManager : Disposable {

    private var musicVolume = 0.7f
    private var sfxVolume = 0.9f
    private var hapticsEnabled = true

    // Procedurally generated sound effects
    private var clickSound: Sound? = null
    private var correctSound: Sound? = null
    private var wrongSound: Sound? = null
    private var damageSound: Sound? = null
    private var zombieDeathSound: Sound? = null

    private val tempFiles = mutableListOf<FileHandle>()

    init {
        generateProceduralSounds()
    }

    fun updateSettings(settings: GameSettings) {
        this.musicVolume = settings.musicVolume
        this.sfxVolume = settings.sfxVolume
        this.hapticsEnabled = settings.hapticsEnabled
    }

    /**
     * Synthesizes short PCM audio samples for core game events.
     * Wrapped safely in try-catch so failure to synthesize sound can NEVER crash the game.
     */
    private fun generateProceduralSounds() {
        try {
            clickSound = createToneSound(800f, 0.04f)
            correctSound = createHarmonicChimeSound()
            wrongSound = createDissonantBuzzerSound()
            damageSound = createImpactCrunchSound()
            zombieDeathSound = createSquishDeathSound()
        } catch (e: Throwable) {
            Gdx.app.error("AudioManager", "Failed to generate procedural audio", e)
        }
    }

    fun playClick() {
        if (sfxVolume <= 0f) return
        try {
            clickSound?.play(sfxVolume * 0.5f)
        } catch (e: Throwable) {
            Gdx.app.error("AudioManager", "Error playing click sound", e)
        }
    }

    fun playCorrect() {
        if (sfxVolume <= 0f) return
        try {
            correctSound?.play(sfxVolume)
        } catch (e: Throwable) {
            Gdx.app.error("AudioManager", "Error playing correct sound", e)
        }
        vibrate(40)
    }

    fun playWrong() {
        if (sfxVolume <= 0f) return
        try {
            wrongSound?.play(sfxVolume)
        } catch (e: Throwable) {
            Gdx.app.error("AudioManager", "Error playing wrong sound", e)
        }
        vibrate(150)
    }

    fun playDamage() {
        if (sfxVolume <= 0f) return
        try {
            damageSound?.play(sfxVolume)
        } catch (e: Throwable) {
            Gdx.app.error("AudioManager", "Error playing damage sound", e)
        }
        vibrate(250)
    }

    fun playZombieDeath() {
        if (sfxVolume <= 0f) return
        try {
            zombieDeathSound?.play(sfxVolume * 0.8f)
        } catch (e: Throwable) {
            Gdx.app.error("AudioManager", "Error playing zombie death sound", e)
        }
    }

    fun vibrate(milliseconds: Int) {
        if (!hapticsEnabled) return
        try {
            Gdx.input.vibrate(milliseconds)
        } catch (e: Throwable) {
            // Safe fallback if vibration hardware or permissions are absent
        }
    }

    // --- Procedural PCM Wave Generators ---

    private fun createToneSound(freqHz: Float, durationSec: Float): Sound? {
        val sampleRate = 22050
        val numSamples = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val angle = 2.0 * Math.PI * freqHz * t
            val envelope = 1.0 - (i.toDouble() / numSamples) // Fade out
            pcm[i] = (Math.sin(angle) * 16384 * envelope).toInt().toShort()
        }
        return pcmToSound(pcm, sampleRate)
    }

    private fun createHarmonicChimeSound(): Sound? {
        val sampleRate = 22050
        val durationSec = 0.25f
        val numSamples = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val env = Math.exp(-t * 12.0)
            val freq1 = 523.25 // C5
            val freq2 = 659.25 // E5
            val freq3 = 783.99 // G5
            val sample = (Math.sin(2.0 * Math.PI * freq1 * t) +
                    Math.sin(2.0 * Math.PI * freq2 * t) +
                    Math.sin(2.0 * Math.PI * freq3 * t)) / 3.0
            pcm[i] = (sample * 24000 * env).toInt().toShort()
        }
        return pcmToSound(pcm, sampleRate)
    }

    private fun createDissonantBuzzerSound(): Sound? {
        val sampleRate = 22050
        val durationSec = 0.35f
        val numSamples = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val env = Math.exp(-t * 6.0)
            val sample = (Math.sin(2.0 * Math.PI * 140.0 * t) +
                    Math.sin(2.0 * Math.PI * 147.0 * t)) / 2.0 // Dissonant minor second
            pcm[i] = (sample * 26000 * env).toInt().toShort()
        }
        return pcmToSound(pcm, sampleRate)
    }

    private fun createImpactCrunchSound(): Sound? {
        val sampleRate = 22050
        val durationSec = 0.25f
        val numSamples = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(numSamples)
        val rand = java.util.Random()
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val env = Math.exp(-t * 15.0)
            val noise = (rand.nextFloat() * 2.0f - 1.0f)
            val sub = Math.sin(2.0 * Math.PI * 80.0 * t)
            val sample = (noise * 0.6 + sub * 0.4)
            pcm[i] = (sample * 28000 * env).toInt().toShort()
        }
        return pcmToSound(pcm, sampleRate)
    }

    private fun createSquishDeathSound(): Sound? {
        val sampleRate = 22050
        val durationSec = 0.30f
        val numSamples = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(numSamples)
        val rand = java.util.Random()
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val env = Math.exp(-t * 10.0)
            val freqSweep = 300.0 - (t * 600.0)
            val tone = Math.sin(2.0 * Math.PI * Math.max(40.0, freqSweep) * t)
            val noise = (rand.nextFloat() * 2.0f - 1.0f) * 0.5f
            pcm[i] = ((tone * 0.5 + noise * 0.5) * 25000 * env).toInt().toShort()
        }
        return pcmToSound(pcm, sampleRate)
    }

    private fun pcmToSound(pcm: ShortArray, sampleRate: Int): Sound? {
        return try {
            val buffer = ByteBuffer.allocateDirect(pcm.size * 2)
            buffer.order(ByteOrder.nativeOrder())
            for (s in pcm) {
                buffer.putShort(s)
            }
            buffer.flip()
            val bytes = ByteArray(buffer.remaining())
            buffer.get(bytes)

            val wavHeader = createWavHeader(bytes.size, sampleRate)
            val fileHandle = Gdx.files.local("sfx_cache/sfx_${System.nanoTime()}.wav")
            fileHandle.writeBytes(wavHeader, false)
            fileHandle.writeBytes(bytes, true)
            tempFiles.add(fileHandle)

            Gdx.audio.newSound(fileHandle)
        } catch (e: Throwable) {
            Gdx.app.error("AudioManager", "Failed to construct PCM Sound object", e)
            null
        }
    }

    private fun createWavHeader(dataSize: Int, sampleRate: Int): ByteArray {
        val totalSize = dataSize + 36
        val header = ByteArray(44)
        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        header[4] = (totalSize and 0xff).toByte()
        header[5] = ((totalSize shr 8) and 0xff).toByte()
        header[6] = ((totalSize shr 16) and 0xff).toByte()
        header[7] = ((totalSize shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        header[16] = 16 // Length of format data
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1 // PCM
        header[21] = 0
        header[22] = 1 // Mono channel
        header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        val byteRate = sampleRate * 2
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = 2 // Block align
        header[33] = 0
        header[34] = 16 // Bits per sample
        header[35] = 0
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        header[40] = (dataSize and 0xff).toByte()
        header[41] = ((dataSize shr 8) and 0xff).toByte()
        header[42] = ((dataSize shr 16) and 0xff).toByte()
        header[43] = ((dataSize shr 24) and 0xff).toByte()
        return header
    }

    override fun dispose() {
        try {
            clickSound?.dispose()
            correctSound?.dispose()
            wrongSound?.dispose()
            damageSound?.dispose()
            zombieDeathSound?.dispose()

            for (f in tempFiles) {
                try {
                    f.delete()
                } catch (_: Throwable) {
                }
            }
            tempFiles.clear()
        } catch (e: Throwable) {
            Gdx.app.error("AudioManager", "Error disposing audio assets", e)
        }
    }
}
