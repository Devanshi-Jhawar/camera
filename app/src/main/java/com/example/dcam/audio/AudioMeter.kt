package com.example.dcam.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max

/**
 * Live peak level of the microphone, in dBFS (0 = full scale, -60 = silence floor).
 *
 * Only runs while the camera is idle. While recording, CameraX holds the microphone, and a second
 * AudioRecord would fail or break the recording's audio track.
 */
class AudioMeter {
    private val _peakDb = MutableStateFlow(FLOOR_DB)
    val peakDb: StateFlow<Float> = _peakDb.asStateFlow()

    /** Reads the microphone until the calling coroutine is cancelled. Releases the mic on exit. */
    @SuppressLint("MissingPermission")
    suspend fun run() {
        val min = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (min <= 0) return
        val rec = AudioRecord(
            MediaRecorder.AudioSource.MIC, RATE, AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT, min * 2,
        )
        if (rec.state != AudioRecord.STATE_INITIALIZED) {
            rec.release()
            return
        }
        val buf = ShortArray(min / 2)
        try {
            rec.startRecording()
            while (currentCoroutineContext().isActive) {
                val n = rec.read(buf, 0, buf.size)
                if (n <= 0) continue
                var peak = 0
                for (i in 0 until n) {
                    val v = abs(buf[i].toInt())
                    if (v > peak) peak = v
                }
                val db = 20f * log10(max(peak / 32768f, 1e-4f))
                _peakDb.value = db.coerceIn(FLOOR_DB, 0f)
            }
        } finally {
            runCatching { rec.stop() }
            rec.release()
            _peakDb.value = FLOOR_DB
        }
    }

    companion object {
        const val FLOOR_DB = -60f
        private const val RATE = 48000
    }
}
