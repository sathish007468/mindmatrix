package com.sante.priceindex.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.sante.priceindex.R

object NotificationHelper {
    private const val CHANNEL_MARKET_ALERTS = "market_alerts"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_MARKET_ALERTS,
                "Market alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Price increases, decreases, daily summaries, and AI alerts"
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    fun showMarketAlert(context: Context, title: String, body: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_MARKET_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_price)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(title.hashCode(), notification)
        }
    }
}
