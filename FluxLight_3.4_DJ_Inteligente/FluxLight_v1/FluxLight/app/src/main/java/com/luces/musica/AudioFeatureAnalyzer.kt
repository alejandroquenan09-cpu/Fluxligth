package com.luces.musica

import kotlin.math.*

/** Offline low-latency audio feature extractor: Hann-windowed 1024 point radix-2 FFT. */
data class AudioFeatures(
    val bands: FloatArray = FloatArray(16),
    val rms: Float = 0f,
    val bass: Float = 0f,
    val lowMid: Float = 0f,
    val mid: Float = 0f,
    val high: Float = 0f,
    val spectralFlux: Float = 0f,
    val onsetStrength: Float = 0f,
    val centroidHz: Float = 0f,
    val vocalActivity: Float = 0f,
    val syllablePulse: Float = 0f
)

/** VocalActivity and syllablePulse are estimates, not voice/source separation. */
class AudioFeatureAnalyzer(private val sampleRate: Int = 44100, private val size: Int = 1024) {
    private val real = FloatArray(size)
    private val imag = FloatArray(size)
    private val previousMagnitude = FloatArray(size / 2)
    private val window = FloatArray(size) { i -> (0.5 - 0.5 * cos(2.0 * PI * i / (size - 1))).toFloat() }
    private val fluxHistory = FloatArray(48)
    private var fluxIndex = 0
    private var fluxCount = 0
    private var previousMid = 0f
    private var midEnvelope = 0f
    private val edges = floatArrayOf(35f,55f,80f,115f,165f,235f,335f,480f,690f,990f,1420f,2030f,2900f,4150f,5950f,8500f,16000f)

    fun analyze(input: FloatArray): AudioFeatures {
        require(input.size >= size) { "FFT input must contain at least $size samples" }
        var rmsSum = 0.0
        for (i in 0 until size) {
            val x = input[i]
            rmsSum += x * x
            real[i] = x * window[i]
            imag[i] = 0f
        }
        val rms = sqrt((rmsSum / size).toFloat())
        fft()
        val mags = FloatArray(size / 2)
        var total = 0f
        var weighted = 0f
        var flux = 0f
        for (i in mags.indices) {
            val m = sqrt(real[i] * real[i] + imag[i] * imag[i]) * (2f / size)
            mags[i] = m
            total += m
            weighted += m * (i * sampleRate.toFloat() / size)
            flux += max(0f, m - previousMagnitude[i])
        }
        val centroid = if (total > 1e-8f) weighted / total else 0f
        val normalizedFlux = flux / (previousMagnitude.sum() + 1e-5f)
        val onset = onsetScore(normalizedFlux)
        for (i in mags.indices) previousMagnitude[i] = mags[i]

        val rawBands = FloatArray(16)
        for (b in 0 until 16) {
            val lowBin = max(1, floor(edges[b] * size / sampleRate).toInt())
            val highBin = min(mags.lastIndex, ceil(edges[b + 1] * size / sampleRate).toInt())
            var sum = 0f
            var count = 0
            for (k in lowBin..max(lowBin, highBin)) if (k in mags.indices) { sum += mags[k]; count++ }
            rawBands[b] = if (count > 0) sum / count else 0f
        }
        val scale = (rawBands.maxOrNull() ?: 0f).coerceAtLeast(1e-5f)
        val normalized = FloatArray(16) { (rawBands[it] / scale).coerceIn(0f, 1f) }
        fun avg(a: Int, b: Int): Float { var s = 0f; for (i in a..b) s += normalized[i]; return s / (b - a + 1) }
        val bass = avg(0, 3)
        val lowMid = avg(4, 6)
        val mid = avg(7, 11)
        val high = avg(12, 15)
        // Midrange activity can be voice, guitar, keys or synth; it is not source separation.
        val voiceRange = avg(6, 12)
        val spectralBalance = (voiceRange / (bass + high + 0.12f)).coerceIn(0f, 1f)
        midEnvelope += (mid - midEnvelope) * if (mid > midEnvelope) 0.42f else 0.10f
        val syllableRise = max(0f, midEnvelope - previousMid)
        previousMid += (midEnvelope - previousMid) * 0.22f
        val syllablePulse = (syllableRise * 9f + onset * 0.45f).coerceIn(0f, 1f)
        val vocalActivity = (0.62f * voiceRange + 0.38f * spectralBalance).coerceIn(0f, 1f)
        return AudioFeatures(normalized, rms, bass, lowMid, mid, high, normalizedFlux.coerceIn(0f, 4f), onset, centroid, vocalActivity, syllablePulse)
    }

    private fun onsetScore(flux: Float): Float {
        val n = fluxCount.coerceAtLeast(1)
        var mean = 0f
        for (i in 0 until n) mean += fluxHistory[i]
        mean /= n
        var variance = 0f
        for (i in 0 until n) { val d = fluxHistory[i] - mean; variance += d * d }
        val sd = sqrt(variance / n).coerceAtLeast(0.0005f)
        val score = if (fluxCount < 4) 0f else ((flux - mean) / (sd * 2.8f + 0.0005f)).coerceIn(0f, 1f)
        fluxHistory[fluxIndex] = flux
        fluxIndex = (fluxIndex + 1) % fluxHistory.size
        fluxCount = min(fluxCount + 1, fluxHistory.size)
        return score
    }

    private fun fft() {
        var j = 0
        for (i in 1 until size) {
            var bit = size shr 1
            while ((j and bit) != 0) { j = j xor bit; bit = bit shr 1 }
            j = j xor bit
            if (i < j) {
                val tr = real[i]; real[i] = real[j]; real[j] = tr
                val ti = imag[i]; imag[i] = imag[j]; imag[j] = ti
            }
        }
        var len = 2
        while (len <= size) {
            val angle = (-2.0 * PI / len).toFloat()
            val wLenR = cos(angle).toFloat()
            val wLenI = sin(angle).toFloat()
            var i = 0
            while (i < size) {
                var wr = 1f; var wi = 0f
                for (k in 0 until len / 2) {
                    val uR = real[i + k]; val uI = imag[i + k]
                    val vR = real[i + k + len / 2] * wr - imag[i + k + len / 2] * wi
                    val vI = real[i + k + len / 2] * wi + imag[i + k + len / 2] * wr
                    real[i + k] = uR + vR; imag[i + k] = uI + vI
                    real[i + k + len / 2] = uR - vR; imag[i + k + len / 2] = uI - vI
                    val nextWr = wr * wLenR - wi * wLenI
                    wi = wr * wLenI + wi * wLenR; wr = nextWr
                }
                i += len
            }
            len = len shl 1
        }
    }
}
