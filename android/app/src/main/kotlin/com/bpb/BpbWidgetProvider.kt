package com.bpb

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/**
 * Compact 1x1 widget using the active BPB Material 3 accent colour.
 * One tap toggles the VPN; the app theme controls the power button and label colours.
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
            val theme = context.getSharedPreferences("bpb_widget_theme", Context.MODE_PRIVATE)
            val primary = theme.getInt("primary", 0xFF2F6BFF.toInt())
            val onPrimary = theme.getInt("onPrimary", 0xFFFFFFFF.toInt())
            val onSurface = theme.getInt("onSurface", 0xFF1C1B1F.toInt())
            val views = RemoteViews(context.packageName, R.layout.widget_bpb)

            views.setInt(R.id.widget_bg_fill, "setColorFilter", primary)
            views.setInt(R.id.widget_power, "setColorFilter", onPrimary)
            views.setTextColor(R.id.widget_label, onSurface)

            views.setContentDescription(
                R.id.widget_root,
                when (state) {
                    CoreManager.State.CONNECTED -> "BPB, on"
                    CoreManager.State.CONNECTING -> "BPB, connecting"
                    CoreManager.State.DISCONNECTING -> "BPB, disconnecting"
                    CoreManager.State.DISCONNECTED -> "BPB, off"
                }
            )
            views.setOnClickPendingIntent(R.id.widget_root, clickIntent(context))
            return views
        }

        private fun clickIntent(context: Context): PendingIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, VpnControlActivity::class.java)
                .setAction(VpnControl.ACTION_TOGGLE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}
