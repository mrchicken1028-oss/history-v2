package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Procedural cinematic sound designer for the "Made by Sihas." launch intro.
 * Synthesizes a 2.9s 44.1kHz 16-bit PCM soundscape off the main thread:
 *  - Warm ambient sub-pad swell (0.0s..2.8s)
 *  - Liquid glass-bubble harmonic shimmer notes tracking the text reveal wave (0.25s..1.45s)
 *  - Lush major-9th crystalline resolve chord when the final period locks in (1.48s)
 */
object SplashSoundEngine {

    private const val SAMPLE_RATE = 44_100
    private const val DURATION_SEC = 2.95

    suspend fun createPreparedTrack(): AudioTrack? = withContext(Dispatchers.Default) {
        try {
            val samples = synthesizeIntroPcm()
            val bufferBytes = samples.size * 2

            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            val track = AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            if (track.state != AudioTrack.STATE_INITIALIZED) {
                track.release()
                return@withContext null
            }

            track.write(samples, 0, samples.size)
            track
        } catch (_: Throwable) {
            null
        }
    }

    private fun synthesizeIntroPcm(): ShortArray {
        val totalSamples = (SAMPLE_RATE * DURATION_SEC).toInt()
        val mix = DoubleArray(totalSamples)

        // 1. Warm velvety ambient pad swell (C3 + G3 + subtle octave breath)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val envIn = (t / 0.55).coerceIn(0.0, 1.0)
            val envOut = ((DURATION_SEC - t) / 0.85).coerceIn(0.0, 1.0)
            val env = envIn * envIn * envOut * envOut
            val vibrato = 1.0 + 0.0022 * sin(2.0 * PI * 3.8 * t)
            val pad =
                0.20 * sin(2.0 * PI * 130.81 * vibrato * t) + // C3 warm fundamental
                0.13 * sin(2.0 * PI * 196.00 * t) +           // G3 fifth
                0.08 * sin(2.0 * PI * 261.63 * t) +           // C4 air
                0.04 * sin(2.0 * PI * 329.63 * t)             // E4 glow
            mix[i] += pad * env * 0.48
        }

        // 2. Soft airy whoosh sweep following the glowing bubble glide (0.18s..1.45s)
        var rng = 0x51A5_1234L
        var lpState = 0.0
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            if (t in 0.12..1.55) {
                // Fast deterministic white noise
                rng = rng * 6364136223846793005L + 1442695040888963407L
                val noise = ((rng ushr 33).toDouble() / Int.MAX_VALUE.toDouble()) * 2.0 - 1.0
                val norm = ((t - 0.12) / 1.43).coerceIn(0.0, 1.0)
                val bell = sin(PI * norm)
                // Gentle moving low-pass filter for silky air motion
                val cutoff = 0.025 + 0.065 * bell
                lpState += cutoff * (noise - lpState)
                mix[i] += lpState * bell * 0.16
            }
        }

        // 3. Liquid glowing bubble chime droplets synced to the staggered letter wave
        // Frequencies follow an uplifting Cmaj9 pentatonic sparkle arc
        val bubbleNotes = listOf(
            0.22 to 523.25,  // C5 ("M")
            0.35 to 587.33,  // D5 ("a")
            0.48 to 659.25,  // E5 ("d")
            0.62 to 783.99,  // G5 ("b")
            0.78 to 880.00,  // A5 ("y")
            0.96 to 987.77,  // B5 ("S")
            1.10 to 1046.50, // C6 ("i")
            1.24 to 1174.66, // D6 ("h")
            1.36 to 1318.51  // E6 ("s")
        )
        for ((startSec, freq) in bubbleNotes) {
            addBubblePluck(mix, startSec, freq, amplitude = 0.14, decayRate = 8.5)
        }

        // 4. Signature crystalline lock-in chord + gentle sub-thump on the final "." (1.46s)
        val lockTime = 1.46
        addSubPulse(mix, lockTime, startFreq = 110.0, endFreq = 58.0, amplitude = 0.34, duration = 0.42)
        addGlassBell(mix, lockTime, 523.25, amplitude = 0.18, decayRate = 2.1)  // C5
        addGlassBell(mix, lockTime + 0.02, 659.25, amplitude = 0.15, decayRate = 2.2) // E5
        addGlassBell(mix, lockTime + 0.04, 783.99, amplitude = 0.14, decayRate = 2.3) // G5
        addGlassBell(mix, lockTime + 0.06, 1174.66, amplitude = 0.11, decayRate = 2.6) // D6 (maj9 shimmer)
        addGlassBell(mix, lockTime + 0.08, 1567.98, amplitude = 0.07, decayRate = 3.2) // G6 sparkle

        // 5. Simple lush studio echo / delay tail (160ms & 320ms soft taps)
        val tap1 = (0.16 * SAMPLE_RATE).toInt()
        val tap2 = (0.32 * SAMPLE_RATE).toInt()
        for (i in tap2 until totalSamples) {
            mix[i] += mix[i - tap1] * 0.22 + mix[i - tap2] * 0.10
        }

        // Soft mastering limiter (tanh) + final fade-out to prevent any click
        val out = ShortArray(totalSamples)
        val fadeSamples = (0.12 * SAMPLE_RATE).toInt()
        for (i in 0 until totalSamples) {
            var v = tanh(mix[i] * 1.15)
            if (i < 400) v *= i / 400.0
            if (i > totalSamples - fadeSamples) {
                v *= (totalSamples - i).toDouble() / fadeSamples.toDouble()
            }
            out[i] = (v * 30_000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun addBubblePluck(
        mix: DoubleArray,
        startSec: Double,
        baseFreq: Double,
        amplitude: Double,
        decayRate: Double
    ) {
        val startIdx = (startSec * SAMPLE_RATE).toInt()
        val len = (0.48 * SAMPLE_RATE).toInt()
        var phase = 0.0
        for (j in 0 until len) {
            val idx = startIdx + j
            if (idx >= mix.size) break
            val t = j.toDouble() / SAMPLE_RATE
            // Signature liquid bubble upward pitch chirp (+14% gentle rise)
            val pitchCurve = baseFreq * (0.94 + 0.12 * (1.0 - exp(-26.0 * t)))
            phase += 2.0 * PI * pitchCurve / SAMPLE_RATE
            val attack = (t / 0.008).coerceIn(0.0, 1.0)
            val env = attack * exp(-decayRate * t)
            val tone = sin(phase) + 0.25 * sin(phase * 2.0)
            mix[idx] += tone * env * amplitude
        }
    }

    private fun addGlassBell(
        mix: DoubleArray,
        startSec: Double,
        freq: Double,
        amplitude: Double,
        decayRate: Double
    ) {
        val startIdx = (startSec * SAMPLE_RATE).toInt()
        val len = (1.35 * SAMPLE_RATE).toInt()
        for (j in 0 until len) {
            val idx = startIdx + j
            if (idx >= mix.size) break
            val t = j.toDouble() / SAMPLE_RATE
            val attack = (t / 0.012).coerceIn(0.0, 1.0)
            val env = attack * exp(-decayRate * t)
            val shimmer = sin(2.0 * PI * freq * t) +
                0.28 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-4.0 * t) +
                0.10 * sin(2.0 * PI * (freq * 3.0) * t) * exp(-6.5 * t)
            mix[idx] += shimmer * env * amplitude
        }
    }

    private fun addSubPulse(
        mix: DoubleArray,
        startSec: Double,
        startFreq: Double,
        endFreq: Double,
        amplitude: Double,
        duration: Double
    ) {
        val startIdx = (startSec * SAMPLE_RATE).toInt()
        val len = (duration * SAMPLE_RATE).toInt()
        var phase = 0.0
        for (j in 0 until len) {
            val idx = startIdx + j
            if (idx >= mix.size) break
            val t = j.toDouble() / SAMPLE_RATE
            val freq = endFreq + (startFreq - endFreq) * exp(-14.0 * t)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val attack = (t / 0.010).coerceIn(0.0, 1.0)
            val env = attack * exp(-7.0 * t)
            mix[idx] += sin(phase) * env * amplitude
        }
    }
}
