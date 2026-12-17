package com.bpb

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.util.Log

/**
 * Lets the home screen widget, launcher shortcuts and automation apps (Tasker, MacroDroid,
 * `adb shell am broadcast`) control the VPN, like the v2rayNG widget actions:
 *
 *  - `com.bpb.action.START`  connect with the last used config
 *  - `com.bpb.action.STOP`   disconnect
 *  - `com.bpb.action.TOGGLE` connect if off, disconnect if on or connecting
 *
 * Starting needs the VPN permission and a saved config, both granted from the app UI the first
 * time. Without them the request is ignored: Android doesn't let a broadcast open the app from
 * the background, and the widget opens the app itself when set-up is needed.
 */
class VpnControlReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BpbControl"
        const val ACTION_START = "com.bpb.action.START"
        const val ACTION_STOP = "com.bpb.action.STOP"
        const val ACTION_TOGGLE = "com.bpb.action.TOGGLE"

        /** Whether a start from the background can go ahead, or the app UI has to be opened. */
        fun canStartWithoutUi(context: Context): Boolean =
            VpnService.prepare(context) == null && ConfigStore.hasConfig(context)

        fun toggleIntent(context: Context): Intent =
            Intent(context, VpnControlReceiver::class.java).setAction(ACTION_TOGGLE)
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_START -> connect(context)
            ACTION_STOP -> BpbVpnService.stop(context)
            ACTION_TOGGLE -> when (CoreManager.state) {
                CoreManager.State.DISCONNECTED -> connect(context)
                CoreManager.State.CONNECTED, CoreManager.State.CONNECTING -> BpbVpnService.stop(context)
                CoreManager.State.DISCONNECTING -> Unit
            }
        }
    }

    private fun connect(context: Context) {
        if (CoreManager.state != CoreManager.State.DISCONNECTED) return
        if (!canStartWithoutUi(context)) {
            Log.w(TAG, "Not connecting: open BPB once to grant VPN permission and save a config")
            return
        }
        try {
            BpbVpnService.start(context)
        } catch (e: Exception) {
            // Android 12+ can refuse to start a foreground service from the background.
            Log.w(TAG, "Could not start the VPN service from the background", e)
        }
    }
}
