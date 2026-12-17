package com.example.data

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sqrt

object WavAudioUtils {
    const val SAMPLE_RATE_HZ = 16_000
    const val CHANNELS = 1
    const val BITS_PER_SAMPLE = 16

    fun buildWavBytes(
        pcmBytes: ByteArray,
        sampleRate: Int = SAMPLE_RATE_HZ,
        channels: Int = CHANNELS,
        bitsPerSample: Int = BITS_PER_SAMPLE
    ): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = (channels * bitsPerSample / 8).toShort()
        val totalDataLen = pcmBytes.size + 36

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalDataLen)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM subchunk size
            putShort(1.toShort()) // AudioFormat = 1 (PCM)
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign)
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(pcmBytes.size)
        }.array()

        return header + pcmBytes
    }

    fun computeRmsNormalized(buffer: ShortArray, sampleCount: Int): Float {
        if (sampleCount <= 0) return 0f
        var sumSquares = 0.0
        for (i in 0 until sampleCount) {
            val sample = buffer[i].toDouble()
            sumSquares += sample * sample
        }
        val rms = sqrt(sumSquares / sampleCount)
        return (rms / 12_000.0).toFloat().coerceIn(0f, 1f)
    }
}

class AudioRecorderHelper {
    private var audioRecord: AudioRecord? = null
    @Volatile
    private var isRecording = false
    private val pcmStream = ByteArrayOutputStream()

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    suspend fun recordUntilStopped(
        maxDurationSeconds: Int = 90,
        onAmplitude: (Float) -> Unit,
        onElapsedSecond: (Int) -> Unit
    ): ByteArray = withContext(Dispatchers.IO) {
        val minBuf = AudioRecord.getMinBufferSize(
            WavAudioUtils.SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            WavAudioUtils.SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            minBuf * 2
        )

        check(recorder.state == AudioRecord.STATE_INITIALIZED) {
            "Microphone could not be initialized on this device."
        }

        pcmStream.reset()
        audioRecord = recorder
        isRecording = true
        val startMs = System.currentTimeMillis()
        var lastSecond = -1

        try {
            recorder.startRecording()
            val shortBuf = ShortArray(minBuf / 2)
            val byteBuf = ByteArray(shortBuf.size * 2)

            while (isActive && isRecording) {
                val readCount = recorder.read(shortBuf, 0, shortBuf.size)
                if (readCount > 0) {
                    ByteBuffer.wrap(byteBuf).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(shortBuf, 0, readCount)
                    pcmStream.write(byteBuf, 0, readCount * 2)
                    onAmplitude(WavAudioUtils.computeRmsNormalized(shortBuf, readCount))
                }
                val elapsedSec = ((System.currentTimeMillis() - startMs) / 1000L).toInt()
                if (elapsedSec != lastSecond) {
                    lastSecond = elapsedSec
                    onElapsedSecond(elapsedSec)
                }
                if (elapsedSec >= maxDurationSeconds) {
                    isRecording = false
                }
            }
        } finally {
            isRecording = false
            runCatching {
                if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    recorder.stop()
                }
            }
            runCatching { recorder.release() }
            audioRecord = null
            onAmplitude(0f)
        }

        val pcmBytes = pcmStream.toByteArray()
        check(pcmBytes.size >= 1600) {
            "Recording was too short or silent. Please speak for at least 1 second."
        }
        WavAudioUtils.buildWavBytes(pcmBytes)
    }

    fun requestStop() {
        isRecording = false
    }
}
