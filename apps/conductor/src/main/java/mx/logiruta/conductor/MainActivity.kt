package mx.logiruta.conductor

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import mx.logiruta.conductor.databinding.ActivityMainBinding
import mx.logiruta.conductor.tracking.RutaService
import mx.logiruta.core.RepositorioEnvios

/** Ruta del dia, seguimiento de ubicacion (primer plano + segundo plano) y evidencia de entrega. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Paso 1: permisos en primer plano (ubicacion precisa y notificaciones).
    private val pedirPrimerPlano =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
            if (resultado[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
                pedirSegundoPlano()
            } else {
                Toast.makeText(this, R.string.permiso_necesario, Toast.LENGTH_LONG).show()
            }
        }

    // Paso 2: ubicacion en segundo plano, solo despues de la divulgacion destacada.
    private val pedirUbicacionSegundoPlano =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (!concedido) Toast.makeText(this, R.string.solo_primer_plano, Toast.LENGTH_LONG).show()
            iniciarServicio()
        }

    private val tomarFoto =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { miniatura ->
            if (miniatura != null) {
                binding.imgEvidencia.setImageBitmap(miniatura)
                Toast.makeText(this, R.string.evidencia_ok, Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.txtParadas.text = RepositorioEnvios.rutaDelDia().joinToString("\n\n") {
            "${it.codigo} - ${it.estado.etiqueta}\n${it.destinatario}\n${it.direccion}"
        }

        binding.btnIniciarRuta.setOnClickListener { iniciarRuta() }
        binding.btnDetenerRuta.setOnClickListener { detenerRuta() }
        binding.btnEvidencia.setOnClickListener { tomarFoto.launch(null) }
        binding.btnValidacion.setOnClickListener {
            startActivity(Intent(this, ValidacionActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        RutaService.oyente = { mostrarUbicacion(it) }
        RutaService.ultima?.let { mostrarUbicacion(it) }
    }

    override fun onStop() {
        RutaService.oyente = null
        super.onStop()
    }

    private fun iniciarRuta() {
        if (tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION)) {
            pedirSegundoPlano()
            return
        }
        val permisos = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= 33) permisos += Manifest.permission.POST_NOTIFICATIONS
        pedirPrimerPlano.launch(permisos.toTypedArray())
    }

    /**
     * Google exige mostrar una explicacion clara dentro de la app y obtener consentimiento
     * antes de solicitar la ubicacion en segundo plano (reporte, seccion 11.3).
     */
    private fun pedirSegundoPlano() {
        if (Build.VERSION.SDK_INT < 29 ||
            tienePermiso(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        ) {
            iniciarServicio()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.divulgacion_titulo)
            .setMessage(R.string.divulgacion_mensaje)
            .setPositiveButton(R.string.aceptar) { _, _ ->
                pedirUbicacionSegundoPlano.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            }
            .setNegativeButton(R.string.ahora_no) { _, _ ->
                // La app sigue funcionando con la ubicacion en primer plano.
                Toast.makeText(this, R.string.solo_primer_plano, Toast.LENGTH_LONG).show()
                iniciarServicio()
            }
            .show()
    }

    private fun iniciarServicio() {
        RutaService.iniciar(this)
        binding.txtEstadoRuta.setText(R.string.estado_activo)
        binding.txtUbicacion.setText(R.string.esperando_gps)
    }

    private fun detenerRuta() {
        RutaService.detener(this)
        binding.txtEstadoRuta.setText(R.string.estado_inactivo)
        binding.txtUbicacion.text = ""
    }

    private fun mostrarUbicacion(ubicacion: Location) {
        binding.txtUbicacion.text =
            getString(R.string.ubicacion_ultima, ubicacion.latitude, ubicacion.longitude)
    }

    private fun tienePermiso(permiso: String) =
        ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED
}
