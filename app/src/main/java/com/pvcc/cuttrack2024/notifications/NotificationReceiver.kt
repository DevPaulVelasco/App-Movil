package com.pvcc.cuttrack2024.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val helper = NotificationHelper(context)
        helper.showNotification(
            "¡Tiempo de un corte!",
            "Han pasado varios días desde tu último corte. ¡Agenda una cita pronto!"
        )
    }
}
