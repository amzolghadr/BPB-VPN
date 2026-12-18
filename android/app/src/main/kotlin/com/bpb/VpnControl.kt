package com.bpb

import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.util.Log

/**
 * On / off / toggle for the VPN from outside the app UI: the home screen widget, launcher
 * shortcuts (long-press the app icon) and automation apps such as Tasker, MacroDroid or
 * `adb shell am broadcast`. Same idea as the v2rayNG widget actions.
 *
 *  - `com.bpb.action.START`  connect with the last used config
 *  - `com.bpb.action.STOP`   disconnect
 *  - `com.bpb.action.TOGGLE` connect if off, disconnect if on or connecting
 *
 * Starting needs the VPN permission and a saved config, both granted from the app the first
 * time. When one is missing, a request that comes from something the user tapped opens the app;
 * a background broadcast is ignored, as Android doesn't let it open the app.
 */
object VpnControl {
    private const val TAG = "BpbControl"
    const val ACTION_START = "com.bpb.action.START"
    const val ACTION_STOP = "com.bpb.action.STOP"
    const val ACTION_TOGGLE = "com.bpb.action.TOGGLE"

    /** Whether a start from the background can go ahead, or the app UI has to be opened. */
    fun canStartWithoutUi(context: Context): Boolean =
        VpnService.prepare(context) == null && ConfigStore.hasConfig(context)

    fun toggleIntent(context: Context): Intent =
        Intent(context, VpnControlReceiver::class.java).setAction(ACTION_TOGGLE)

    /** [userInitiated]: the request comes from a tap (shortcut), so the app may be opened. */
    fun handle(context: Context, action: String?, userInitiated: Boolean) {
        when (action) {
            ACTION_START -> connect(context, userInitiated)
            ACTION_STOP -> BpbVpnService.stop(context)
            ACTION_TOGGLE -> when (CoreManager.state) {
                CoreManager.State.DISCONNECTED -> connect(context, userInitiated)
                CoreManager.State.CONNECTED, CoreManager.State.CONNECTING -> BpbVpnService.stop(context)
                CoreManager.State.DISCONNECTING -> Unit
            }
        }
    }

    private fun connect(context: Context, userInitiated: Boolean) {
        if (CoreManager.state != CoreManager.State.DISCONNECTED) return
        if (!canStartWithoutUi(context)) {
            if (userInitiated) {
                context.startActivity(
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } else {
                Log.w(TAG, "Not connecting: open BPB once to grant VPN permission and save a config")
            }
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
