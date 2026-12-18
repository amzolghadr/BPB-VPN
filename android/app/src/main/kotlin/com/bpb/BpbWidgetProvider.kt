package com.bpb

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/**
 * Home screen widget: a 1x1 round power button. One tap turns the VPN on or off; its colour shows
 * the state (green on, amber connecting, grey off).
 */
class BpbWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        manager.updateAppWidget(appWidgetIds, buildViews(context))
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, BpbWidgetProvider::class.java))
            if (ids.isEmpty()) return
            manager.updateAppWidget(ids, buildViews(context))
        }

        private fun buildViews(context: Context): RemoteViews {
            val state = CoreManager.state
            val views = RemoteViews(context.packageName, R.layout.widget_bpb)
            views.setInt(
                R.id.widget_bg,
                "setBackgroundResource",
                when (state) {
                    CoreManager.State.CONNECTED -> R.drawable.widget_bg_on
                    CoreManager.State.CONNECTING, CoreManager.State.DISCONNECTING -> R.drawable.widget_bg_busy
                    CoreManager.State.DISCONNECTED -> R.drawable.widget_bg_off
                }
            )
            views.setContentDescription(
                R.id.widget_root,
                when (state) {
                    CoreManager.State.CONNECTED -> "BPB, on"
                    CoreManager.State.CONNECTING -> "BPB, connecting"
                    CoreManager.State.DISCONNECTING -> "BPB, disconnecting"
                    CoreManager.State.DISCONNECTED -> "BPB, off"
                }
            )
            views.setOnClickPendingIntent(R.id.widget_root, clickIntent(context, state))
            return views
        }

        private fun clickIntent(context: Context, state: CoreManager.State): PendingIntent {
            // Turning on needs the app first when the VPN permission or a config is missing.
            val needsApp = state == CoreManager.State.DISCONNECTED &&
                !VpnControl.canStartWithoutUi(context)
            return if (needsApp) {
                PendingIntent.getActivity(
                    context, 0,
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            } else {
                PendingIntent.getBroadcast(
                    context, 0, VpnControl.toggleIntent(context),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            }
        }
    }
}
