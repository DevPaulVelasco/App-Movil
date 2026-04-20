package com.pvcc.cuttrack2024

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_TOKEN", "Token actualizado: $token")
        // Aquí deberías enviar el token al backend si es necesario
        sendTokenToBackend(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d("FCM_MSG", "Notificación recibida: ${remoteMessage.notification?.body}")
    }

    private fun sendTokenToBackend(token: String) {
        // Implementar la llamada a la API si Alejandro la tiene lista
    }
}
