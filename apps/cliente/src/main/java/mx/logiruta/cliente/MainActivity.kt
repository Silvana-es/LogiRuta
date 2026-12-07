package mx.logiruta.cliente

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.Calendar
import mx.logiruta.cliente.databinding.ActivityMainBinding
import mx.logiruta.core.Envio
import mx.logiruta.core.RepositorioEnvios

/**
 * Pantalla principal de LogiRuta Cliente: rastreo, programacion de entrega,
 * notificaciones y ubicacion aproximada (solo en primer plano y opcional).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var envioActual: Envio? = null

    private val pedirNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            binding.txtNotificaciones.setText(
                if (concedido) R.string.notif_activas else R.string.notif_denegadas
            )
            if (concedido) envioActual?.let { Notificaciones.notificarEstado(this, it) }
        }

    private val pedirUbicacion =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) mostrarUbicacionAproximada() else binding.txtUbicacion.setText(R.string.ubicacion_denegada)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Notificaciones.crearCanal(this)

        binding.btnRastrear.setOnClickListener { rastrear() }
        binding.btnProgramar.setOnClickListener { elegirFechaEntrega() }
        binding.btnNotificaciones.setOnClickListener { activarNotificaciones() }
        binding.btnUbicacion.setOnClickListener { solicitarUbicacionAproximada() }
        binding.btnValidacion.setOnClickListener {
            startActivity(Intent(this, ValidacionActivity::class.java))
        }
        binding.btnPrivacidad.setOnClickListener {
            startActivity(Intent(this, PrivacidadActivity::class.java))
        }
    }

    private fun rastrear() {
        val codigo = binding.inputCodigo.text.toString()
        if (codigo.isBlank()) {
            binding.inputCodigo.error = getString(R.string.codigo_vacio)
            return
        }
        val envio = RepositorioEnvios.buscar(codigo)
        envioActual = envio
        if (envio == null) {
            binding.txtResultado.setText(R.string.envio_no_encontrado)
            return
        }
        val texto = buildString {
            appendLine("${envio.codigo} - ${envio.estado.etiqueta}")
            appendLine("Destinatario: ${envio.destinatario}")
            appendLine("Dirección: ${envio.direccion}")
            appendLine()
            envio.historial.forEach { appendLine("- ${it.fecha}: ${it.descripcion}") }
        }
        binding.txtResultado.text = texto.trimEnd()
        Notificaciones.notificarEstado(this, envio)
    }

    private fun elegirFechaEntrega() {
        val envio = envioActual
        if (envio == null) {
            Toast.makeText(this, R.string.primero_rastrea, Toast.LENGTH_SHORT).show()
            return
        }
        val hoy = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, anio, mes, dia ->
                val fecha = "%02d/%02d/%d".format(dia, mes + 1, anio)
                binding.txtProgramacion.text = getString(R.string.entrega_programada, fecha, envio.codigo)
            },
            hoy.get(Calendar.YEAR),
            hoy.get(Calendar.MONTH),
            hoy.get(Calendar.DAY_OF_MONTH)
        ).apply { datePicker.minDate = hoy.timeInMillis }.show()
    }

    /** El permiso se pide "en contexto": solo cuando el usuario toca el boton. */
    private fun activarNotificaciones() {
        if (Build.VERSION.SDK_INT >= 33 && !Notificaciones.tienePermiso(this)) {
            pedirNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            binding.txtNotificaciones.setText(R.string.notif_activas)
            envioActual?.let { Notificaciones.notificarEstado(this, it) }
        }
    }

    private fun solicitarUbicacionAproximada() {
        val permiso = Manifest.permission.ACCESS_COARSE_LOCATION
        if (ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED) {
            mostrarUbicacionAproximada()
        } else {
            pedirUbicacion.launch(permiso)
        }
    }

    private fun mostrarUbicacionAproximada() {
        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        // Con permiso aproximado solo se consultan proveedores de red/pasivo (nunca GPS).
        val ubicacion = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .mapNotNull { proveedor ->
                try {
                    lm.getLastKnownLocation(proveedor)
                } catch (_: SecurityException) {
                    null
                } catch (_: IllegalArgumentException) {
                    null
                }
            }
            .maxByOrNull { it.time }
        binding.txtUbicacion.text = if (ubicacion != null) {
            getString(R.string.ubicacion_ok, ubicacion.latitude, ubicacion.longitude)
        } else {
            getString(R.string.ubicacion_no_disponible)
        }
    }
}
