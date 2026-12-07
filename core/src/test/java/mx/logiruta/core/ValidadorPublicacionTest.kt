package mx.logiruta.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorPublicacionTest {

    private val permisosCliente = setOf(
        "android.permission.INTERNET",
        "android.permission.POST_NOTIFICATIONS",
        "android.permission.ACCESS_COARSE_LOCATION"
    )

    private val permisosConductor = setOf(
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_BACKGROUND_LOCATION",
        "android.permission.FOREGROUND_SERVICE",
        "android.permission.FOREGROUND_SERVICE_LOCATION"
    )

    @Test
    fun clienteConfiguradoCorrectamenteAprueba() {
        val r = ValidadorPublicacion.validar(36, "1.0.0", permisosCliente, true, true)
        assertTrue(ValidadorPublicacion.todoAprobado(r))
    }

    @Test
    fun clientePublicoConUbicacionEnSegundoPlanoFalla() {
        val permisos = permisosCliente + "android.permission.ACCESS_BACKGROUND_LOCATION"
        val r = ValidadorPublicacion.validar(36, "1.0.0", permisos, true, true)
        assertFalse(ValidadorPublicacion.todoAprobado(r))
    }

    @Test
    fun apiObjetivoBajaFalla() {
        val r = ValidadorPublicacion.validar(34, "1.0.0", permisosCliente, true, true)
        assertFalse(ValidadorPublicacion.todoAprobado(r))
    }

    @Test
    fun versionSinFormatoSemanticoFalla() {
        val r = ValidadorPublicacion.validar(36, "1.0", permisosCliente, true, true)
        assertFalse(ValidadorPublicacion.todoAprobado(r))
    }

    @Test
    fun sinPoliticaDePrivacidadFalla() {
        val r = ValidadorPublicacion.validar(36, "1.0.0", permisosCliente, true, false)
        assertFalse(ValidadorPublicacion.todoAprobado(r))
    }

    @Test
    fun conductorConServicioDeUbicacionAprueba() {
        val r = ValidadorPublicacion.validar(36, "1.0.0", permisosConductor, false, true)
        assertTrue(ValidadorPublicacion.todoAprobado(r))
    }

    @Test
    fun conductorSinPermisoDeServicioDeUbicacionFalla() {
        val permisos = permisosConductor - "android.permission.FOREGROUND_SERVICE_LOCATION"
        val r = ValidadorPublicacion.validar(36, "1.0.0", permisos, false, true)
        assertFalse(ValidadorPublicacion.todoAprobado(r))
    }

    @Test
    fun repositorioBuscaSinImportarMayusculas() {
        assertNotNull(RepositorioEnvios.buscar(" lr-1001 "))
        assertNull(RepositorioEnvios.buscar("XX-0000"))
    }

    @Test
    fun rutaDelDiaExcluyeEntregados() {
        val ruta = RepositorioEnvios.rutaDelDia()
        assertTrue(ruta.none { it.estado == EstadoEnvio.ENTREGADO })
        assertEquals(3, ruta.size)
    }
}
