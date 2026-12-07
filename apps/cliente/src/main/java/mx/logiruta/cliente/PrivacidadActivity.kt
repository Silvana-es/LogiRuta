package mx.logiruta.cliente

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import mx.logiruta.cliente.databinding.ActivityPrivacidadBinding

/** Resumen de la politica de privacidad con enlace a la version publicada. */
class PrivacidadActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityPrivacidadBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnAbrirPolitica.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.URL_POLITICA)))
        }
    }
}
