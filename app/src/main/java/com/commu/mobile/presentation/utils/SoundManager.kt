package com.commu.mobile.presentation.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.annotation.RawRes
import java.io.IOException

object IMediaPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var audioManager: AudioManager? = null

    /**
     * NEW FUNCTION: Plays the default system ringtone
     */
    fun playDefaultRingtone(context: Context) {
        stopSound()

        // 1. Get the system default ringtone URI
        val ringtoneUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

        val manager = audioManager ?: context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager = manager

        // 2. Important: Ensure Mode is NORMAL for ringing (not Communication)
        // This ensures the sound plays through the main speaker and uses Ring volume.
        manager.mode = AudioManager.MODE_NORMAL

        // 3. attributes for RINGTONE (Distinct from Voice Call)
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        // 4. Manual MediaPlayer setup (required for URI)
        mediaPlayer = MediaPlayer().apply {
            try {
                setDataSource(context, ringtoneUri)
                setAudioAttributes(attributes)
                isLooping = true // Ringtones should always loop
                prepare() // transform the URI into playable audio
                start()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }
    fun playSound(context: Context, @RawRes soundRes: Int, looping: Boolean = true, useSpeaker: Boolean) {
        stopSound()

        // Initialize Audio Manager
        val manager = audioManager ?: context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager = manager

        //  Set the Output Route (Earpiece vs Speaker)
        setAudioOutput(useSpeaker)

        //  Define Attributes: specific for Voice Calls
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

        mediaPlayer = MediaPlayer.create(context, soundRes, attributes, 0).apply {
            isLooping = looping
            start()
        }
    }

    fun setAudioOutput(useSpeaker: Boolean) {
        val manager = audioManager ?: return

        // Vital: Mode must be Communication for Earpiece to work
        manager.mode = AudioManager.MODE_IN_COMMUNICATION

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+
            val devices = manager.availableCommunicationDevices
            val targetDevice = if (useSpeaker) {
                devices.find { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
            } else {
                devices.find { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
            }
            if (targetDevice != null) manager.setCommunicationDevice(targetDevice)
        } else {
            // Android 11 and below
            @Suppress("DEPRECATION")
            manager.isSpeakerphoneOn = useSpeaker
        }
    }

    fun stopSound() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null

        // Reset System Audio Settings
        val manager = audioManager ?: return
        manager.mode = AudioManager.MODE_NORMAL

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            manager.clearCommunicationDevice()
        } else {
            @Suppress("DEPRECATION")
            manager.isSpeakerphoneOn = false
        }
    }
}

