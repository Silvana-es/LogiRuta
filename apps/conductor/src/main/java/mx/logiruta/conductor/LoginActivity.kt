package mx.logiruta.conductor

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import mx.logiruta.conductor.databinding.ActivityLoginBinding

/**
 * Acceso de repartidores. DEMO: solo valida el formato del correo corporativo y del codigo MFA.
 * En produccion se sustituye por SSO corporativo con MFA real (reporte, seccion 5: acceso
 * solo con cuentas corporativas con MFA).
 */
class LoginActivity : AppCompatActivity() {

    private val correoCorporativo = Regex("^[A-Za-z0-9._%+-]+@logiruta\\.mx$")
    private val codigoMfa = Regex("^\\d{6}$")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnEntrar.setOnClickListener {
            val correo = binding.inputCorreo.text.toString().trim()
            val mfa = binding.inputMfa.text.toString()
            when {
                !correoCorporativo.matches(correo) ->
                    binding.inputCorreo.error = getString(R.string.error_correo)
                !codigoMfa.matches(mfa) ->
                    binding.inputMfa.error = getString(R.string.error_mfa)
                else -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            }
        }
    }
}
