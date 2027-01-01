package com.example.voice

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlin.math.sqrt

/**
 * Monitors real microphone RMS amplitude when RECORD_AUDIO permission is granted.
 * Safely emits 0f if hardware audio recording is unavailable.
 */
@SuppressLint("MissingPermission")
fun observeMicLevel(enabled: Boolean): Flow<Float> = flow {
    if (!enabled) {
        emit(0f)
        return@flow
    }
    val sampleRate = 16000
    val channelConfig = AudioFormat.CHANNEL_IN_MONO
    val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    val minBuffer = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
    if (minBuffer <= 0) {
        emit(0f)
        return@flow
    }

    var recorder: AudioRecord? = null
    try {
        recorder = AudioRecord(
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            sampleRate,
            channelConfig,
            audioFormat,
            minBuffer.coerceAtLeast(2048),
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            emit(0f)
            return@flow
        }
        val buffer = ShortArray(minBuffer / 2)
        recorder.startRecording()
        while (currentCoroutineContext().isActive) {
            val read = recorder.read(buffer, 0, buffer.size)
            if (read > 0) {
                var sum = 0.0
                for (i in 0 until read) {
                    val sample = buffer[i] / 32768.0
                    sum += sample * sample
                }
                val rms = sqrt(sum / read).toFloat()
                val normalized = (rms * 5.5f).coerceIn(0f, 1f)
                emit(normalized)
            }
            delay(80)
        }
    } catch (_: Exception) {
        emit(0f)
    } finally {
        try {
            if (recorder?.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                recorder.stop()
            }
            recorder?.release()
        } catch (_: Exception) {
        }
    }
}.flowOn(Dispatchers.IO)
