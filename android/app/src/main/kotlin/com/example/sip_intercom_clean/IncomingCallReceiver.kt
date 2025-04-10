package com.example.sip_intercom_clean

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.sip.SipAudioCall
import android.net.sip.SipManager
import android.util.Log

class IncomingCallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            val sipManager = SipManager.newInstance(context)
            val call = sipManager.takeAudioCall(intent, null)
            call.startAudio()
            call.setSpeakerMode(true)
            Log.d("SIP", "Incoming call auto-answered in receiver")
        } catch (e: Exception) {
            Log.e("SIP", "Error handling incoming call", e)
        }
    }
}