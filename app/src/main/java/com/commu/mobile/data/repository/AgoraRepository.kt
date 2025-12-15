package com.commu.mobile.data.repository

import android.content.Context
import com.commu.mobile.BuildConfig
import com.commu.mobile.R
import dagger.hilt.android.qualifiers.ApplicationContext
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class AgoraRepository @Inject constructor(
    @param:ApplicationContext private val icontext: Context
) {
    private var rtcEngine: RtcEngine? = null
    private val myAppId = BuildConfig.AGORA_APP_ID


    fun init(mRtcEventHandler:IRtcEngineEventHandler ){
        try {
            val config = RtcEngineConfig().apply {
                mContext = icontext
                mAppId = myAppId
                mEventHandler = mRtcEventHandler
            }
            rtcEngine = RtcEngine.create(config)
            rtcEngine!!.setEnableSpeakerphone(false)
        } catch (e: Exception) {
            throw RuntimeException("Error initializing RTC engine: ${e.message}")
        }
    }

    fun joinChannel(channelName: String, token:String?, userId: String) {
        val options = ChannelMediaOptions().apply {
            clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
            channelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION
            publishMicrophoneTrack = true
            publishCameraTrack = true
        }
        rtcEngine!!.joinChannelWithUserAccount(token, channelName, userId, options)
    }

    fun muteLocalAudio(isMuted: Boolean) {
        rtcEngine?.muteLocalAudioStream(isMuted)
    }
    fun muteLocalVideo(isMuted: Boolean) {
        rtcEngine?.muteLocalVideoStream(isMuted)
    }
    fun setSpeakerEnabled(enabled: Boolean) {
        rtcEngine?.setEnableSpeakerphone(enabled)
    }
    fun leaveChannel(){
        rtcEngine?.leaveChannel()
    }
}