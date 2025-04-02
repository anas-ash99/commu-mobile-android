package com.commu.mobile.data.reposotiry

import android.content.Context
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig

class AgoraRepository(context: Context) {
    private var rtcEngine: RtcEngine? = null
    private val token = "007eJxTYNA23jLp8m7pogvzd+x2vsfy7da7HwaKIldY6wN4OV879x1UYDC1sDBKSzZOMUtJMzYxs0yzNEwzMDVMTUkySE00SjE1eV70Jr0hkJHh2rsKFkYGCATxeRhKUotL4pMzEvPyUnMYGADTSyTu"
    private val myAppId = "5882fc3d6df3469f91f051edb0ea2d54"
    private val mRtcEventHandler = object : IRtcEngineEventHandler() {
        override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
            super.onJoinChannelSuccess(channel, uid, elapsed)
            println("Joined channel $channel")
        }

        override fun onUserJoined(uid: Int, elapsed: Int) {
            println("User joined: $uid")
        }

        override fun onError(err: Int) {
            super.onError(err)
            println("error $err")

        }
        override fun onUserOffline(uid: Int, reason: Int) {
            super.onUserOffline(uid, reason)
            println("User offline: $uid")

        }
    }


    init {
        try {
            val config = RtcEngineConfig().apply {
                mContext = context
                mAppId = myAppId
                mEventHandler = mRtcEventHandler
            }
            rtcEngine = RtcEngine.create(config)
        } catch (e: Exception) {
            throw RuntimeException("Error initializing RTC engine: ${e.message}")
        }
    }

    fun joinChannel(channelName: String) {
        val options = ChannelMediaOptions().apply {
            clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
            channelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION
            publishMicrophoneTrack = true
            publishCameraTrack = true
        }
        rtcEngine!!.joinChannel(token, channelName, 0, options)
    }
}