package mx.logiruta.conductor.tracking

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import mx.logiruta.conductor.MainActivity
import mx.logiruta.conductor.R

/**
 * Servicio en primer plano de tipo "location": comparte la ruta durante la jornada con una
 * notificacion persistente y visible (requisito de Google Play para ubicacion continua).
 * En esta demo la ubicacion solo se muestra en pantalla; no se envia a ningun servidor.
 */
class RutaService : Service() {

    private lateinit var locationManager: LocationManager

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            ultima = location
            oyente?.invoke(location)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        crearCanal()
        val notificacion = construirNotificacion()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(ID_NOTIFICACION, notificacion, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } else {
            startForeground(ID_NOTIFICACION, notificacion)
        }
        iniciarActualizaciones()
        return START_STICKY
    }

    override fun onDestroy() {
        locationManager.removeUpdates(listener)
        ultima = null
        super.onDestroy()
    }

    private fun iniciarActualizaciones() {
        val permitido = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!permitido || !locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            stopSelf()
            return
        }
        try {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER, INTERVALO_MS, DISTANCIA_MIN_M, listener
            )
        } catch (_: SecurityException) {
            stopSelf()
        }
    }

    private fun crearCanal() {
        val canal = NotificationChannel(
            CANAL_ID, getString(R.string.canal_ruta), NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    private fun construirNotificacion(): Notification {
        val abrir = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle(getString(R.string.notif_ruta_titulo))
            .setContentText(getString(R.string.notif_ruta_texto))
            .setOngoing(true)
            .setContentIntent(abrir)
            .build()
    }

    companion object {
        private const val CANAL_ID = "ruta_en_curso"
        private const val ID_NOTIFICACION = 1001
        private const val INTERVALO_MS = 10_000L
        private const val DISTANCIA_MIN_M = 20f

        @Volatile
        var ultima: Location? = null

        /** Lo asigna la pantalla visible para recibir actualizaciones (hilo principal). */
        @Volatile
        var oyente: ((Location) -> Unit)? = null

        fun iniciar(context: Context) {
            ContextCompat.startForegroundService(context, Intent(context, RutaService::class.java))
        }

        fun detener(context: Context) {
            context.stopService(Intent(context, RutaService::class.java))
        }
    }
}
