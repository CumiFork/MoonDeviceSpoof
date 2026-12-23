package com.cumifork.moondevicespoof

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class RotateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val country = intent.getStringExtra("country") ?: "ml"
        val res = PresetManager.rotate(context, country)
        resultData = "OK|${res["country"]}|DEV=${res["device"]}|AID=${res["android_id"]}|WID=${res["widevine_id"]}|SER=${res["serial"]}"
    }
}
