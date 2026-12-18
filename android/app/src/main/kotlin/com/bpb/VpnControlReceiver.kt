package com.bpb

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Broadcast entry for [VpnControl]: Tasker, MacroDroid, `adb shell am broadcast` and the widget. */
class VpnControlReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        VpnControl.handle(context, intent.action, userInitiated = false)
    }
}
