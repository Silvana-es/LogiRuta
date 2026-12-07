package mx.logiruta.cliente

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import mx.logiruta.core.Envio

/** Canal y avisos de estado del paquete. */
object Notificaciones {

    private const val CANAL_ID = "estado_envio"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val canal = NotificationChannel(
                CANAL_ID,
                context.getString(R.string.canal_nombre),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }

    fun tienePermiso(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun notificarEstado(context: Context, envio: Envio) {
        if (!tienePermiso(context)) return
        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(context.getString(R.string.notif_titulo, envio.codigo))
            .setContentText(envio.estado.etiqueta)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(envio.codigo.hashCode(), notificacion)
        } catch (_: SecurityException) {
            // El usuario revoco el permiso entre la comprobacion y el aviso: se ignora.
        }
    }
}
