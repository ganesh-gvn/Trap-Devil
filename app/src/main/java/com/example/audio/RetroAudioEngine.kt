package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural retro chiptune synthesizer using AudioTrack.
 * Generates punchy arcade SFX and looping background music with zero external audio assets.
 */
class RetroAudioEngine {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var sfxEnabled: Boolean = true

    @Volatile
    var bgmEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) stopMusic()
            else if (wantMusicPlaying) startMusic(currentBossMode)
        }

    private var wantMusicPlaying = false
    private var currentBossMode = false
    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null

    private enum class Wave { SQUARE, TRIANGLE, SAW, NOISE, SINE }

    private fun noteFreq(midi: Int): Float = (440.0 * 2.0.pow((midi - 69) / 12.0)).toFloat()

    private fun synthTone(
        startFreq: Float,
        endFreq: Float,
        durationSec: Float,
        wave: Wave,
        volume: Float = 0.25f,
        duty: Float = 0.5f
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += freq / sampleRate
            val frac = phase - phase.toLong()
            val sample = when (wave) {
                Wave.SQUARE -> if (frac < duty) 1f else -1f
                Wave.TRIANGLE -> if (frac < 0.5) (frac * 4 - 1).toFloat() else (3 - frac * 4).toFloat()
                Wave.SAW -> (frac * 2 - 1).toFloat()
                Wave.SINE -> sin(frac * 2 * PI).toFloat()
                Wave.NOISE -> (Random.nextFloat() * 2f - 1f)
            }
            val env = when {
                t < 0.04f -> t / 0.04f
                else -> (1f - t).pow(0.75f)
            }
            val v = (sample * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = v.toShort()
        }
        return out
    }

    private fun concat(vararg arrays: ShortArray): ShortArray {
        val total = arrays.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (a in arrays) {
            a.copyInto(result, offset)
            offset += a.size
        }
        return result
    }

    // Pre-synthesized crisp retro SFX clips
    private val sfxJump by lazy { synthTone(260f, 540f, 0.11f, Wave.SQUARE, 0.16f, 0.35f) }
    private val sfxDoubleJump by lazy {
        concat(
            synthTone(380f, 680f, 0.07f, Wave.SQUARE, 0.16f, 0.25f),
            synthTone(520f, 880f, 0.08f, Wave.TRIANGLE, 0.20f)
        )
    }
    private val sfxSpring by lazy {
        concat(
            synthTone(200f, 760f, 0.12f, Wave.SQUARE, 0.17f, 0.5f),
            synthTone(500f, 1080f, 0.10f, Wave.TRIANGLE, 0.18f)
        )
    }
    private val sfxTrapTrigger by lazy {
        synthTone(720f, 1180f, 0.075f, Wave.SQUARE, 0.13f, 0.25f)
    }
    private val sfxSpikePop by lazy {
        concat(
            synthTone(190f, 920f, 0.045f, Wave.SAW, 0.14f),
            synthTone(600f, 200f, 0.05f, Wave.NOISE, 0.12f)
        )
    }
    private val sfxCrumble by lazy {
        concat(
            synthTone(180f, 60f, 0.12f, Wave.NOISE, 0.18f),
            synthTone(110f, 45f, 0.09f, Wave.SQUARE, 0.12f)
        )
    }
    private val sfxBonk by lazy {
        concat(
            synthTone(260f, 110f, 0.08f, Wave.TRIANGLE, 0.30f),
            synthTone(160f, 80f, 0.06f, Wave.NOISE, 0.15f)
        )
    }
    private val sfxFakeDoor by lazy {
        concat(
            synthTone(392f, 370f, 0.14f, Wave.SAW, 0.15f),
            synthTone(349f, 330f, 0.14f, Wave.SAW, 0.15f),
            synthTone(311f, 240f, 0.28f, Wave.SAW, 0.16f)
        )
    }
    private val sfxDeathA by lazy {
        concat(
            synthTone(540f, 280f, 0.09f, Wave.SQUARE, 0.20f),
            synthTone(260f, 90f, 0.22f, Wave.SAW, 0.20f),
            synthTone(140f, 60f, 0.10f, Wave.NOISE, 0.15f)
        )
    }
    private val sfxDeathB by lazy {
        concat(
            synthTone(680f, 900f, 0.05f, Wave.SQUARE, 0.18f),
            synthTone(440f, 110f, 0.26f, Wave.SQUARE, 0.18f, 0.25f)
        )
    }
    private val sfxDeathC by lazy {
        concat(
            synthTone(190f, 70f, 0.18f, Wave.NOISE, 0.22f),
            synthTone(220f, 82f, 0.16f, Wave.TRIANGLE, 0.25f)
        )
    }
    private val sfxLevelClear by lazy {
        concat(
            synthTone(noteFreq(60), noteFreq(60), 0.08f, Wave.SQUARE, 0.17f, 0.5f),
            synthTone(noteFreq(64), noteFreq(64), 0.08f, Wave.SQUARE, 0.17f, 0.5f),
            synthTone(noteFreq(67), noteFreq(67), 0.08f, Wave.SQUARE, 0.17f, 0.5f),
            synthTone(noteFreq(72), noteFreq(72), 0.22f, Wave.SQUARE, 0.20f, 0.5f)
        )
    }
    private val sfxBossHit by lazy {
        concat(
            synthTone(480f, 140f, 0.10f, Wave.SAW, 0.22f),
            synthTone(220f, 65f, 0.16f, Wave.NOISE, 0.22f)
        )
    }
    private val sfxBossVictory by lazy {
        val notes = listOf(60, 64, 67, 72, 71, 72, 76, 79, 84)
        concat(*notes.mapIndexed { idx, m ->
            val dur = if (idx == notes.lastIndex) 0.45f else 0.09f
            synthTone(noteFreq(m), noteFreq(m), dur, Wave.SQUARE, 0.18f, 0.5f)
        }.toTypedArray())
    }
    private val sfxGravity by lazy {
        synthTone(240f, 920f, 0.20f, Wave.TRIANGLE, 0.22f)
    }
    private val sfxReverse by lazy {
        concat(
            synthTone(660f, 340f, 0.08f, Wave.SQUARE, 0.16f),
            synthTone(340f, 680f, 0.08f, Wave.SQUARE, 0.16f),
            synthTone(680f, 300f, 0.10f, Wave.SQUARE, 0.16f)
        )
    }
    private val sfxClick by lazy { synthTone(620f, 820f, 0.045f, Wave.SQUARE, 0.10f, 0.25f) }

    fun playJump() = playPcm(sfxJump)
    fun playDoubleJump() = playPcm(sfxDoubleJump)
    fun playSpring() = playPcm(sfxSpring)
    fun playTrapTrigger() = playPcm(sfxTrapTrigger)
    fun playSpikePop() = playPcm(sfxSpikePop)
    fun playCrumble() = playPcm(sfxCrumble)
    fun playBonk() = playPcm(sfxBonk)
    fun playFakeDoor() = playPcm(sfxFakeDoor)
    fun playDeath() {
        val clip = when (Random.nextInt(3)) {
            0 -> sfxDeathA
            1 -> sfxDeathB
            else -> sfxDeathC
        }
        playPcm(clip)
    }
    fun playLevelClear() = playPcm(sfxLevelClear)
    fun playBossHit() = playPcm(sfxBossHit)
    fun playBossVictory() = playPcm(sfxBossVictory)
    fun playGravityFlip() = playPcm(sfxGravity)
    fun playReverse() = playPcm(sfxReverse)
    fun playClick() = playPcm(sfxClick)

    private val activeSfxCount = AtomicInteger(0)

    private fun playPcm(pcm: ShortArray) {
        if (!sfxEnabled) return
        if (activeSfxCount.get() >= 6) return
        activeSfxCount.incrementAndGet()
        scope.launch {
            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L / sampleRate) + 40L
                delay(durationMs)
            } catch (_: Throwable) {
                // Safe ignore on environments without active audio mixer
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
                activeSfxCount.decrementAndGet()
            }
        }
    }

    fun startMusic(bossMode: Boolean = false) {
        wantMusicPlaying = true
        if (!bgmEnabled) return
        if (musicJob?.isActive == true && currentBossMode == bossMode) return
        currentBossMode = bossMode
        stopMusicInternal()

        musicJob = scope.launch {
            val pattern = buildMusicLoop(bossMode)
            try {
                val bufSize = maxOf(
                    AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    ),
                    4096
                )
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
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(bufSize)
                    .build()
                musicTrack = track
                track.play()

                val chunk = 1024
                var offset = 0
                while (isActive && bgmEnabled && wantMusicPlaying) {
                    val toWrite = minOf(chunk, pattern.size - offset)
                    val written = track.write(pattern, offset, toWrite)
                    if (written < 0) break
                    offset += written
                    if (offset >= pattern.size) offset = 0
                }
            } catch (_: Throwable) {
                // Ignore audio output errors gracefully
            } finally {
                try {
                    musicTrack?.stop()
                    musicTrack?.release()
                } catch (_: Throwable) {
                }
                musicTrack = null
            }
        }
    }

    fun pauseMusic() {
        stopMusicInternal()
    }

    fun resumeMusic() {
        if (wantMusicPlaying && bgmEnabled) {
            startMusic(currentBossMode)
        }
    }

    private val audioLock = Any()

    fun stopMusic() {
        wantMusicPlaying = false
        stopMusicInternal()
    }

    private fun stopMusicInternal() {
        musicJob?.cancel()
        musicJob = null
        synchronized(audioLock) {
            try {
                musicTrack?.stop()
                musicTrack?.release()
            } catch (_: Throwable) {
            }
            musicTrack = null
        }
    }

    fun release() {
        stopMusic()
    }

    /**
     * Synthesizes a cheerful, mischievous chiptune loop (normal vs intense boss theme).
     */
    private fun buildMusicLoop(boss: Boolean): ShortArray {
        val bpm = if (boss) 152 else 128
        val stepSec = 60f / bpm / 2f // eighth notes
        val stepSamples = (sampleRate * stepSec).toInt()

        val melody = if (boss) {
            intArrayOf(
                64, 0, 64, 67, 69, 0, 71, 69,
                67, 0, 64, 62, 60, 0, 64, 0,
                65, 0, 65, 69, 72, 0, 71, 69,
                67, 66, 65, 64, 62, 0, 60, 59
            )
        } else {
            // Cheeky bouncy minor-pentatonic mischief tune
            intArrayOf(
                69, 0, 72, 0, 74, 72, 69, 0,
                67, 0, 69, 0, 64, 0, 0, 0,
                69, 0, 72, 0, 76, 74, 72, 0,
                71, 0, 67, 0, 69, 0, 64, 0
            )
        }

        val bass = if (boss) {
            intArrayOf(
                40, 40, 47, 40, 45, 45, 48, 45,
                43, 43, 47, 43, 40, 40, 38, 38,
                41, 41, 45, 41, 48, 48, 47, 45,
                43, 42, 41, 40, 38, 38, 35, 35
            )
        } else {
            intArrayOf(
                45, 0, 52, 0, 45, 0, 48, 0,
                43, 0, 50, 0, 40, 0, 47, 0,
                45, 0, 52, 0, 48, 0, 55, 0,
                47, 0, 43, 0, 45, 0, 40, 0
            )
        }

        val total = stepSamples * melody.size
        val out = ShortArray(total)
        var mPhase = 0.0
        var bPhase = 0.0

        for (step in melody.indices) {
            val mNote = melody[step]
            val bNote = bass[step]
            val mFreq = if (mNote > 0) noteFreq(mNote) else 0f
            val bFreq = if (bNote > 0) noteFreq(bNote) else 0f
            val hasHat = if (boss) step % 2 == 1 else step % 4 == 2
            val hasKick = step % 4 == 0

            for (i in 0 until stepSamples) {
                val localT = i.toFloat() / stepSamples
                var mix = 0f

                if (mFreq > 0f) {
                    mPhase += mFreq / sampleRate
                    val mf = mPhase - mPhase.toLong()
                    val mWave = if (mf < 0.25) 1f else -1f
                    val env = (1f - localT * 0.7f).coerceAtLeast(0f)
                    mix += mWave * env * 0.065f
                }

                if (bFreq > 0f) {
                    bPhase += bFreq / sampleRate
                    val bf = bPhase - bPhase.toLong()
                    val bWave = if (bf < 0.5) (bf * 4 - 1).toFloat() else (3 - bf * 4).toFloat()
                    val env = (1f - localT * 0.5f).coerceAtLeast(0f)
                    mix += bWave * env * 0.09f
                }

                if (hasKick && localT < 0.25f) {
                    val kEnv = 1f - (localT / 0.25f)
                    val kFreq = 120f * kEnv + 45f
                    mix += sin(localT * kFreq * 2 * PI).toFloat() * kEnv * 0.08f
                }

                if (hasHat && localT < 0.14f) {
                    val hEnv = 1f - (localT / 0.14f)
                    mix += (Random.nextFloat() * 2f - 1f) * hEnv * 0.03f
                }

                out[step * stepSamples + i] = (mix * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
        }
        return out
    }
}
