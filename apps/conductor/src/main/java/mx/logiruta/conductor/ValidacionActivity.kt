package mx.logiruta.conductor

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import mx.logiruta.conductor.databinding.ActivityValidacionBinding
import mx.logiruta.core.PermisosApp
import mx.logiruta.core.ValidadorPublicacion

/** Checklist de validacion previa a produccion para la app interna (reporte, seccion 10). */
class ValidacionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityValidacionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val resultados = ValidadorPublicacion.validar(
            applicationInfo.targetSdkVersion,
            BuildConfig.VERSION_NAME,
            PermisosApp.declarados(this),
            false, // LogiRuta Conductor es interna (distribucion privada)
            BuildConfig.URL_POLITICA.isNotBlank()
        )

        val texto = buildString {
            appendLine(getString(R.string.validacion_encabezado, BuildConfig.VERSION_NAME))
            appendLine()
            resultados.forEach {
                appendLine("${if (it.aprobado) "[OK]" else "[X]"} ${it.criterio}")
                appendLine("      ${it.detalle}")
            }
            appendLine()
            append(
                getString(
                    if (ValidadorPublicacion.todoAprobado(resultados)) R.string.validacion_ok
                    else R.string.validacion_pendiente
                )
            )
        }
        binding.txtChecklist.text = texto
    }
}
