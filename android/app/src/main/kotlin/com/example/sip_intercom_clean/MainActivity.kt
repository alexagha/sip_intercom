package com.example.sip_intercom_clean

import android.app.PendingIntent
import android.content.Intent
import android.content.Context
import android.net.sip.*
import android.os.Bundle
import android.util.Log
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    private val CHANNEL = "sip"
    private lateinit var sipManager: SipManager
    private var sipProfile: SipProfile? = null
    private var sipAudioCall: SipAudioCall? = null
    private lateinit var sipChannel: MethodChannel

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        sipChannel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL)
        sipChannel.setMethodCallHandler { call, result ->
            when (call.method) {
                "initSip" -> {
                    initSip()
                    result.success(null)
                }
                "answerCall" -> {
                    sipAudioCall?.answerCall(30)
                    sipAudioCall?.startAudio()
                    sipAudioCall?.setSpeakerMode(true)
                    sipChannel.invokeMethod("onSipEvent", "Call answered")
                    result.success(null)
                }
                "hangUp" -> {
                    sipAudioCall?.endCall()
                    sipChannel.invokeMethod("onSipEvent", "Call ended")
                    result.success(null)
                }
                "openGate" -> {
                    Log.d("SIP", "Gate relay trigger - implement as needed")
                    result.success(null)
                }
                else -> result.notImplemented()
            }
        }
    }

    private fun initSip() {
        try {
            if (!SipManager.isApiSupported(this)) {
                Log.e("SIP", "SIP API not supported")
                sipChannel.invokeMethod("onSipEvent", "SIP not supported on device")
                return
            }

            sipManager = SipManager.newInstance(this)
            val builder = SipProfile.Builder("1001", "pbx.macrohat.co.uk")
            builder.setPassword("changeme123")
            builder.setPort(5060)
            builder.setProtocol("UDP")
            sipProfile = builder.build()

            val intent = SipDemoBroadcastReceiver.createIncomingCallPendingIntent(this)
            val listener = object : SipRegistrationListener {
                override fun onRegistering(localProfileUri: String) {
                    Log.d("SIP", "Registering...")
                    sipChannel.invokeMethod("onSipEvent", "Registering...")
                }

                override fun onRegistrationDone(localProfileUri: String, expiryTime: Long) {
                    Log.d("SIP", "Registration done")
                    sipChannel.invokeMethod("onSipEvent", "Registered as 1001")
                }

                override fun onRegistrationFailed(localProfileUri: String, errorCode: Int, errorMessage: String) {
                    Log.e("SIP", "Registration failed: $errorMessage")
                    sipChannel.invokeMethod("onSipEvent", "Registration failed")
                }
            }

            sipManager.open(sipProfile, intent, null)
            sipManager.setRegistrationListener(sipProfile?.uriString, listener)

        } catch (e: Exception) {
            Log.e("SIP", "Error initializing SIP", e)
            sipChannel.invokeMethod("onSipEvent", "Error: ${e.localizedMessage}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            sipAudioCall?.close()
            sipProfile?.let { sipManager.close(it.uriString) }
        } catch (e: Exception) {
            Log.e("SIP", "Error on destroy", e)
        }
    }

    object SipDemoBroadcastReceiver {
        fun createIncomingCallPendingIntent(context: Context) =
            PendingIntent.getBroadcast(
                context,
                0,
                Intent().setAction("android.SipDemo.INCOMING_CALL"),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
    }
}