// Archivo de compilacion raiz: solo declara los plugins; cada modulo los aplica.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
}
